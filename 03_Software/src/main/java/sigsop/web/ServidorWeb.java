package sigsop.web;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.util.HexFormat;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.logging.Level;
import java.util.logging.Logger;
import sigsop.config.Contenedor;
import sigsop.dominio.AccesoDenegado;
import sigsop.dominio.NoEncontrado;
import sigsop.dominio.Usuario;

/**
 * Servidor HTTP de SIGSOP-Lab basado en {@code com.sun.net.httpserver} (incluido en
 * el JDK). Interpreta cada petición, recupera la sesión y el usuario, delega en el
 * enrutador y traduce las excepciones a páginas de error sin exponer detalles
 * internos. Agrega las cabeceras de seguridad a todas las respuestas.
 */
public final class ServidorWeb {

    private static final Logger REGISTRO = Logger.getLogger("sigsop.acceso");
    private static final SecureRandom ALEATORIO = new SecureRandom();

    /** Política de seguridad de contenido: solo recursos propios, sin scripts en línea. */
    static final String CSP = "default-src 'self'; img-src 'self' data:; style-src 'self'; script-src 'self'; "
            + "form-action 'self'; frame-ancestors 'none'; base-uri 'none'";

    private final HttpServer servidor;
    private final ExecutorService hilos;
    private final ScheduledExecutorService mantenimiento = Executors.newSingleThreadScheduledExecutor();
    private final Enrutador enrutador;
    private final GestorDeSesiones sesiones;
    private final Contenedor contenedor;
    private final Plantilla plantilla;
    private final boolean cookieSegura;

    /**
     * Crea el servidor (sin iniciarlo).
     *
     * @param contenedor servicios de la aplicación
     * @param host       interfaz de red
     * @param puerto     puerto (0 = cualquiera libre)
     * @param numeroHilos hilos que atienden peticiones
     * @param sesiones   gestor de sesiones
     * @param enrutador  rutas registradas
     * @throws IOException si el puerto no está disponible
     */
    public ServidorWeb(Contenedor contenedor, String host, int puerto, int numeroHilos, GestorDeSesiones sesiones,
                       Enrutador enrutador) throws IOException {
        this.contenedor = contenedor;
        this.sesiones = sesiones;
        this.enrutador = enrutador;
        this.plantilla = new Plantilla(contenedor);
        this.cookieSegura = contenedor.configuracion().booleano("seguridad.cookieSegura");
        this.servidor = HttpServer.create(new InetSocketAddress(host, puerto), 128);
        this.hilos = Executors.newFixedThreadPool(numeroHilos);
        this.servidor.setExecutor(hilos);
        this.servidor.createContext("/", this::atender);
    }

    /** Inicia el servidor y la depuración periódica de sesiones. */
    public void iniciar() {
        servidor.start();
        mantenimiento.scheduleAtFixedRate(sesiones::depurar, 5, 5, TimeUnit.MINUTES);
    }

    /** Detiene el servidor esperando hasta 1 segundo a las peticiones en curso. */
    public void detener() {
        servidor.stop(1);
        mantenimiento.shutdownNow();
        // Se espera a las peticiones en curso: interrumpir una escritura cerraría el archivo de la base.
        hilos.shutdown();
        try {
            if (!hilos.awaitTermination(10, TimeUnit.SECONDS)) {
                hilos.shutdownNow();
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        contenedor.close();
    }

    /** @return puerto en el que escucha */
    public int puerto() {
        return servidor.getAddress().getPort();
    }

    private void atender(HttpExchange intercambio) throws IOException {
        long inicio = System.nanoTime();
        Peticion peticion = null;
        Respuesta respuesta;
        try {
            peticion = interpretar(intercambio);
            respuesta = despachar(peticion);
        } catch (Peticion.CuerpoDemasiadoGrande e) {
            respuesta = error(peticion, 413, "Contenido demasiado grande", e.getMessage());
        } catch (Peticion.MalFormada e) {
            respuesta = error(peticion, 400, "Petición no válida", e.getMessage());
        } catch (RuntimeException e) {
            respuesta = errorInterno(peticion, e);
        }
        escribir(intercambio, peticion, respuesta);
        if (REGISTRO.isLoggable(Level.INFO)) {
            REGISTRO.info(String.format("%s %s -> %d (%d ms)%s", intercambio.getRequestMethod(),
                    intercambio.getRequestURI().getRawPath(), respuesta.estado(), (System.nanoTime() - inicio) / 1_000_000,
                    peticion != null && peticion.usuario() != null ? " usuario=" + peticion.usuario().getNombreUsuario() : ""));
        }
    }

    private Peticion interpretar(HttpExchange intercambio) throws IOException {
        URI uri = intercambio.getRequestURI();
        String metodo = intercambio.getRequestMethod().toUpperCase();
        String cuerpo = "POST".equals(metodo) ? Peticion.leerCuerpo(intercambio.getRequestBody()) : "";
        Peticion p = new Peticion(metodo, uri.getPath() == null ? "/" : uri.getPath(),
                Peticion.decodificar(uri.getRawQuery()), Peticion.decodificar(cuerpo),
                Peticion.cookies(intercambio.getRequestHeaders().get("Cookie")));
        Sesion sesion = sesiones.buscar(p.cookie(GestorDeSesiones.COOKIE));
        if (sesion != null) {
            p.sesion(sesion);
            if (sesion.usuarioId() != null) {
                Usuario u = contenedor.repositorios().usuarios().buscarPorId(sesion.usuarioId()).orElse(null);
                if (u != null && u.isActivo()) {
                    p.usuario(u);
                } else {
                    sesiones.cerrar(sesion);
                    p.sesion(null);
                }
            }
        }
        return p;
    }

    private Respuesta despachar(Peticion p) {
        Enrutador.Coincidencia c = enrutador.buscar(p.metodo(), p.ruta());
        if (c == null) {
            return error(p, 404, "Página no encontrada", "La dirección solicitada no existe.");
        }
        if (c.metodoNoPermitido()) {
            return error(p, 405, "Método no permitido", "La operación no está disponible por este medio.")
                    .conCabecera("Allow", "GET, POST");
        }
        p.parametrosRuta(c.parametros());
        try {
            return c.manejador().manejar(p);
        } catch (AccesoDenegado e) {
            return error(p, 403, "Acceso denegado", e.getMessage());
        } catch (NoEncontrado e) {
            return error(p, 404, "No encontrado", e.getMessage());
        } catch (RuntimeException e) {
            throw e;
        } catch (Exception e) {
            return errorInterno(p, e);
        }
    }

    private Respuesta error(Peticion p, int estado, String titulo, String mensaje) {
        Peticion contexto = p != null ? p : new Peticion("GET", "/", Map.of(), Map.of(), Map.of());
        String cuerpo = "<div class=\"tarjeta error-pagina\"><p>" + Html.e(mensaje) + "</p>"
                + "<p><a class=\"boton\" href=\"/\">Volver al inicio</a></p></div>";
        return Respuesta.html(estado, plantilla.pagina(contexto, titulo, cuerpo));
    }

    private Respuesta errorInterno(Peticion p, Exception e) {
        String incidente = HexFormat.of().formatHex(new byte[] {(byte) ALEATORIO.nextInt(), (byte) ALEATORIO.nextInt(),
            (byte) ALEATORIO.nextInt()}).toUpperCase();
        Logger.getLogger(ServidorWeb.class.getName()).log(Level.SEVERE, "Incidente " + incidente, e);
        return error(p, 500, "Error interno", "Ocurrió un error inesperado. Código de incidente: " + incidente
                + ". Sus datos no se perdieron; intente de nuevo o informe el código al administrador.");
    }

    private void escribir(HttpExchange intercambio, Peticion p, Respuesta r) throws IOException {
        var cabeceras = intercambio.getResponseHeaders();
        cabeceras.set("Content-Type", r.tipo());
        cabeceras.set("Content-Security-Policy", CSP);
        cabeceras.set("X-Content-Type-Options", "nosniff");
        cabeceras.set("X-Frame-Options", "DENY");
        cabeceras.set("Referrer-Policy", "same-origin");
        cabeceras.set("Permissions-Policy", "camera=(), microphone=(), geolocation=()");
        if (!r.tipo().startsWith("text/css") && !r.tipo().startsWith("text/javascript")) {
            cabeceras.set("Cache-Control", "no-store");
        }
        r.cabeceras().forEach(cabeceras::set);
        if (p != null) {
            for (String cookie : p.cookiesNuevas()) {
                cabeceras.add("Set-Cookie", cookie);
            }
        }
        byte[] cuerpo = r.cuerpo();
        boolean sinCuerpo = r.estado() == 303 || "HEAD".equalsIgnoreCase(intercambio.getRequestMethod());
        if (sinCuerpo) {
            // El servidor del JDK 17 cierra la conexión tras una respuesta vacía: se avisa para que el cliente no la reutilice.
            cabeceras.set("Connection", "close");
        }
        intercambio.sendResponseHeaders(r.estado(), sinCuerpo ? -1 : cuerpo.length);
        if (!sinCuerpo) {
            try (OutputStream salida = intercambio.getResponseBody()) {
                salida.write(cuerpo);
            }
        }
        intercambio.close();
    }

    /**
     * Valor de la cabecera Set-Cookie para una sesión.
     *
     * @param sesion sesión (o {@code null} para borrar la cookie)
     * @return cabecera
     */
    String cookie(Sesion sesion) {
        return cookieDeSesion(sesion, cookieSegura);
    }

    /**
     * Construye la cookie de sesión: HttpOnly, SameSite=Lax y Secure si se configuró HTTPS.
     *
     * @param sesion sesión o {@code null} para expirarla
     * @param segura agregar el atributo Secure
     * @return cabecera Set-Cookie
     */
    static String cookieDeSesion(Sesion sesion, boolean segura) {
        String valor = sesion == null ? "" : sesion.id();
        return GestorDeSesiones.COOKIE + "=" + valor + "; Path=/; HttpOnly; SameSite=Lax"
                + (segura ? "; Secure" : "") + (sesion == null ? "; Max-Age=0" : "");
    }

    /**
     * Texto UTF-8 como bytes (ayuda para recursos estáticos).
     *
     * @param texto texto
     * @return bytes
     */
    static byte[] utf8(String texto) {
        return texto.getBytes(StandardCharsets.UTF_8);
    }
}
