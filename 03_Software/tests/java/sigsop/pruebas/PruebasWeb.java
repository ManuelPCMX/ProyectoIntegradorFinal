package sigsop.pruebas;

import static sigsop.pruebas.Verificador.contiene;
import static sigsop.pruebas.Verificador.esVerdadero;
import static sigsop.pruebas.Verificador.sonIguales;

import java.net.http.HttpResponse;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import sigsop.Aplicacion;
import sigsop.config.Configuracion;
import sigsop.web.ServidorWeb;

/**
 * Pruebas funcionales, de seguridad y de aceptación a través de HTTP real: se inicia
 * el servidor en un puerto libre con los datos semilla y se navega como lo haría un
 * usuario (CP-30 a CP-40).
 */
final class PruebasWeb {

    private static final Pattern FOLIO = Pattern.compile("/solicitudes/(SOL-\\d{4}-\\d{4})");

    private PruebasWeb() {
    }

    static void ejecutar(Verificador v) {
        Logger.getLogger("sigsop").setLevel(Level.WARNING);
        Logger.getLogger("").setLevel(Level.WARNING);
        RelojAjustable reloj = new RelojAjustable(LocalDateTime.of(2026, 12, 15, 9, 0));
        ServidorWeb servidor;
        try {
            Path datos = Files.createTempDirectory("sigsop-web");
            Configuracion config = Configuracion.de(Map.of("servidor.puerto", "0", "servidor.host", "127.0.0.1",
                    "datos.directorio", datos.toString(), "persistencia.tipo", "archivo", "datos.semilla", "true"));
            servidor = Aplicacion.iniciar(config, reloj);
        } catch (Exception e) {
            v.grupo("Aplicación web (HTTP)", "Funcional");
            v.prueba("CP-30", "El servidor web inicia", () -> {
                throw new AssertionError("No se pudo iniciar el servidor: " + e.getMessage(), e);
            });
            return;
        }
        int puerto = servidor.puerto();
        try {
            ejecutarCasos(v, puerto, reloj);
        } finally {
            servidor.detener();
        }
    }

    private static void ejecutarCasos(Verificador v, int puerto, RelojAjustable reloj) {
        v.grupo("Control de acceso y seguridad web", "Seguridad");

        v.prueba("CP-30", "Sin sesión no hay acceso: las páginas redirigen al inicio de sesión y los envíos se rechazan (RNF-03)", () -> {
            Navegador anonimo = new Navegador(puerto);
            for (String ruta : new String[] {"/", "/solicitudes", "/solicitudes/SOL-2026-0001", "/reportes", "/admin/usuarios"}) {
                HttpResponse<String> r = anonimo.get(ruta);
                sonIguales(303, r.statusCode(), "redirección en " + ruta);
                esVerdadero(r.headers().firstValue("Location").orElse("").startsWith("/login?destino="), "destino a /login");
            }
            sonIguales(403, anonimo.postCrudo("/solicitudes", "descripcion=hola").statusCode(), "POST sin sesión");
            HttpResponse<String> mala = new Navegador(puerto).iniciarSesion("docente1", "incorrecta");
            sonIguales(401, mala.statusCode(), "credenciales inválidas");
            contiene(mala.body(), "Usuario o contraseña incorrectos.", "mensaje genérico");
        });

        v.prueba("CP-31", "Cada rol solo accede a sus funciones: un solicitante recibe «Acceso denegado» (403) (RNF-03)", () -> {
            Navegador docente = sesion(puerto, "docente1", "Usuario2026");
            for (String ruta : new String[] {"/reportes", "/reportes/exportar.csv", "/admin/usuarios", "/admin/catalogos"}) {
                HttpResponse<String> r = docente.get(ruta);
                sonIguales(403, r.statusCode(), "estado en " + ruta);
                contiene(r.body(), "Acceso denegado", "mensaje en " + ruta);
            }
            sonIguales(403, docente.get("/solicitudes/SOL-2026-0003").statusCode(), "solicitud de otro usuario");
            sonIguales(403, docente.post("/solicitudes/SOL-2026-0004/asignar", Map.of("tecnico", "3", "prioridad", "MEDIA")).statusCode(),
                    "asignar siendo solicitante");
            Navegador tecnico = sesion(puerto, "tecnico1", "Tecnico2026");
            sonIguales(403, tecnico.get("/reportes").statusCode(), "técnico en reportes");
            sonIguales(403, tecnico.get("/solicitudes/SOL-2026-0004").statusCode(), "técnico en solicitud de otro técnico");
            sonIguales(200, tecnico.get("/solicitudes/SOL-2026-0003").statusCode(), "técnico en su solicitud");
        });

        v.prueba("CP-32", "Los formularios sin token CSRF válido se rechazan con 403 (incluido el inicio de sesión)", () -> {
            Navegador docente = sesion(puerto, "docente1", "Usuario2026");
            Map<String, String> datos = datosValidos("Prueba CSRF: el monitor parpadea.");
            sonIguales(403, docente.postCrudo("/solicitudes", Navegador.codificar(datos)).statusCode(), "sin token");
            Map<String, String> conTokenFalso = new LinkedHashMap<>(datos);
            conTokenFalso.put("_csrf", "token-falso");
            sonIguales(403, docente.post("/solicitudes", conTokenFalso).statusCode(), "token falso");
            Navegador otro = new Navegador(puerto);
            otro.get("/login");
            sonIguales(403, otro.postCrudo("/login", "usuario=docente1&contrasena=Usuario2026").statusCode(), "login sin token");
        });

        v.prueba("CP-33", "El texto capturado se muestra escapado: no se ejecuta HTML ni JavaScript (XSS)", () -> {
            Navegador docente = sesion(puerto, "docente1", "Usuario2026");
            HttpResponse<String> r = docente.post("/solicitudes", datosValidos("<script>alert('xss')</script> <img src=x onerror=alert(1)>"));
            sonIguales(303, r.statusCode(), "registro");
            HttpResponse<String> detalle = docente.get(r.headers().firstValue("Location").orElseThrow());
            contiene(detalle.body(), "&lt;script&gt;alert(&#39;xss&#39;)&lt;/script&gt;", "texto escapado");
            esVerdadero(!detalle.body().contains("<script>alert") && !detalle.body().contains("<img src=x"), "sin etiquetas activas");
        });

        v.prueba("CP-34", "Cabeceras de seguridad, cookie HttpOnly/SameSite y nueva sesión al autenticarse (fijación de sesión)", () -> {
            Navegador n = new Navegador(puerto);
            HttpResponse<String> login = n.get("/login");
            String anonima = n.cookieDeSesion();
            esVerdadero(login.headers().firstValue("Content-Security-Policy").orElse("").contains("script-src 'self'"), "CSP");
            sonIguales("DENY", login.headers().firstValue("X-Frame-Options").orElse(""), "X-Frame-Options");
            sonIguales("nosniff", login.headers().firstValue("X-Content-Type-Options").orElse(""), "nosniff");
            sonIguales("no-store", login.headers().firstValue("Cache-Control").orElse(""), "sin caché");
            String cookie = login.headers().firstValue("Set-Cookie").orElse("");
            esVerdadero(cookie.contains("HttpOnly") && cookie.contains("SameSite=Lax"), "atributos de la cookie: " + cookie);
            n.post("/login", Map.of("usuario", "alumno1", "contrasena", "Usuario2026"));
            esVerdadero(anonima != null && !anonima.equals(n.cookieDeSesion()), "el identificador de sesión cambia al autenticarse");
            sonIguales(403, n.post("/logout", Map.of()).statusCode(), "el token CSRF de la sesión anónima ya no es válido");
            n.get("/");
            HttpResponse<String> salir = n.post("/logout", Map.of());
            sonIguales(303, salir.statusCode(), "cierre de sesión");
            sonIguales(303, n.get("/").statusCode(), "tras salir ya no hay acceso");
        });

        v.prueba("CP-46", "Tras iniciar sesión solo se redirige a rutas locales: se rechazan //sitio, /\\sitio y URL absolutas (DEF-05)", () -> {
            for (String destino : new String[] {"//evil.example", "/\\evil.example", "https://evil.example", "/\t/evil.example"}) {
                sonIguales("/", destinoTrasEntrar(puerto, destino), "destino externo " + destino);
            }
            sonIguales("/solicitudes", destinoTrasEntrar(puerto, "/solicitudes"), "destino local");
        });

        v.prueba("CP-60", "Al cambiar o restablecer la contraseña se cierran las demás sesiones del usuario (MEJ-02, RNF-03)", () -> {
            Navegador admin = sesion(puerto, "admin", "Admin2026");
            sonIguales(303, admin.post("/admin/usuarios", Map.of("usuario", "sesiones60", "nombre", "Usuario de Sesiones",
                    "correo", "sesiones60@laboratorios.local", "rol", "SOLICITANTE", "contrasena", "Inicial2026")).statusCode(), "alta");
            Navegador propio = sesion(puerto, "sesiones60", "Inicial2026");
            Navegador ajeno = sesion(puerto, "sesiones60", "Inicial2026");
            Navegador otroUsuario = sesion(puerto, "docente1", "Usuario2026");

            sonIguales(422, propio.post("/cuenta/contrasena", Map.of("actual", "equivocada1", "nueva", "Cambiada2026",
                    "confirmacion", "Cambiada2026")).statusCode(), "cambio rechazado");
            sonIguales(200, ajeno.get("/").statusCode(), "un cambio rechazado no cierra sesiones");

            sonIguales(303, propio.post("/cuenta/contrasena", Map.of("actual", "Inicial2026", "nueva", "Cambiada2026",
                    "confirmacion", "Cambiada2026")).statusCode(), "cambio aceptado");
            sonIguales(200, propio.get("/").statusCode(), "la sesión que hizo el cambio sigue activa");
            sonIguales(303, ajeno.get("/").statusCode(), "la otra sesión del usuario se cerró");

            Navegador segundo = sesion(puerto, "sesiones60", "Cambiada2026");
            String ruta = "/admin/usuarios/" + idDeUsuario(admin, "sesiones60") + "/contrasena";
            admin.post(ruta, Map.of("contrasena", "corta"));
            sonIguales(200, segundo.get("/").statusCode(), "un restablecimiento rechazado no cierra sesiones");
            admin.post(ruta, Map.of("contrasena", "Temporal2026"));
            sonIguales(303, propio.get("/").statusCode(), "restablecer cierra la primera sesión");
            sonIguales(303, segundo.get("/").statusCode(), "restablecer cierra la segunda sesión");
            sonIguales(200, admin.get("/admin/usuarios").statusCode(), "la sesión del administrador sigue activa");
            sonIguales(200, otroUsuario.get("/").statusCode(), "las sesiones de otros usuarios no se tocan");
            sesion(puerto, "sesiones60", "Temporal2026");
        });

        v.prueba("CP-63", "Una redirección avisa que la conexión se cierra, para que el siguiente envío no se pierda (#54)", () -> {
            HttpResponse<String> r = new Navegador(puerto).get("/solicitudes");
            sonIguales(303, r.statusCode(), "redirección");
            sonIguales("close", r.headers().firstValue("Connection").orElse("sin cabecera"), "cabecera Connection");
        });

        v.grupo("Flujos completos por HTTP", "Aceptación");

        v.prueba("CP-35", "Flujo completo: registrar → asignar → atender → cerrar → consultar historial y avisos (EA-01, EA-03, EA-07)", () -> {
            Navegador docente = sesion(puerto, "docente1", "Usuario2026");
            HttpResponse<String> alta = docente.post("/solicitudes", Map.of("laboratorio", "3", "equipo", "8", "tipoFalla", "3",
                    "descripcion", "El equipo LR-PC05 no tiene instalado el simulador de redes.", "impacto", "si"));
            sonIguales(303, alta.statusCode(), "registro");
            String folio = folio(alta.headers().firstValue("Location").orElseThrow());
            contiene(docente.get("/solicitudes/" + folio).body(), "registrada. Guarde el folio", "mensaje con el folio");

            Navegador coordinacion = sesion(puerto, "coordinacion", "Coord2026");
            contiene(coordinacion.get("/").body(), folio, "aparece en «Pendientes de asignar»");
            reloj.avanzarMinutos(10);
            coordinacion.get("/solicitudes/" + folio);
            sonIguales(303, coordinacion.post("/solicitudes/" + folio + "/asignar", Map.of("tecnico", "3", "prioridad", "ALTA")).statusCode(),
                    "asignación");
            contiene(coordinacion.get("/solicitudes/" + folio).body(), "Asignación guardada", "confirmación");

            Navegador tecnico = sesion(puerto, "tecnico1", "Tecnico2026");
            tecnico.get("/solicitudes/" + folio);
            tecnico.post("/solicitudes/" + folio + "/estado", Map.of("estado", "EN_ATENCION", "comentario", "Instalando el simulador."));
            tecnico.get("/solicitudes/" + folio);
            HttpResponse<String> sinSolucion = tecnico.post("/solicitudes/" + folio + "/cerrar", Map.of("solucion", ""));
            contiene(tecnico.get(sinSolucion.headers().firstValue("Location").orElseThrow()).body(), "Describa la solución",
                    "no permite cerrar sin solución (EA-04)");
            tecnico.post("/solicitudes/" + folio + "/cerrar", Map.of("solucion", "Se instaló el simulador de redes y se verificó."));

            String final_ = docente.get("/solicitudes/" + folio).body();
            contiene(final_, "estado-cerrada", "el solicitante ve la solicitud cerrada");
            contiene(final_, "Se instaló el simulador de redes", "ve la solución");
            esVerdadero(final_.split("<li>", -1).length - 1 >= 4, "historial con registro, asignación, cambio y cierre");
            String avisos = docente.get("/notificaciones").body();
            contiene(avisos, "Solicitud " + folio + " cerrada", "aviso de cierre");
            contiene(avisos, "Solicitud " + folio + " asignada", "aviso de asignación");
        });

        v.prueba("CP-36", "Un formulario incompleto responde 422, marca los campos y conserva lo capturado (CU-01 A1)", () -> {
            Navegador docente = sesion(puerto, "docente1", "Usuario2026");
            HttpResponse<String> r = docente.post("/solicitudes", Map.of("laboratorio", "", "equipo", "", "tipoFalla", "2",
                    "descripcion", "Texto que debe conservarse", "impacto", ""));
            sonIguales(422, r.statusCode(), "estado");
            contiene(r.body(), "Revise los campos marcados", "aviso general");
            contiene(r.body(), "Seleccione el laboratorio.", "error de laboratorio");
            contiene(r.body(), "Texto que debe conservarse", "descripción conservada");
            contiene(r.body(), "aria-invalid=\"true\"", "campos marcados para lectores de pantalla");
        });

        v.prueba("CP-37", "El punto de salud responde OK con la versión liberada (operación y verificación de despliegue)", () -> {
            HttpResponse<String> r = new Navegador(puerto).get("/salud");
            sonIguales(200, r.statusCode(), "estado HTTP");
            contiene(r.body(), "\"estado\":\"OK\"", "estado del servicio");
            esVerdadero(r.body().matches(".*\"version\":\"\\d+\\.\\d+\\.\\d+[^\"]*\".*"), "versión: " + r.body());
            esVerdadero(r.headers().firstValue("Content-Type").orElse("").startsWith("application/json"), "JSON");
        });

        v.prueba("CP-38", "Errores previsibles: 404 y 405 sin detalles internos, 400 para datos mal formados y 413 para cuerpos enormes", () -> {
            Navegador docente = sesion(puerto, "docente1", "Usuario2026");
            HttpResponse<String> noExiste = docente.get("/no-existe");
            sonIguales(404, noExiste.statusCode(), "ruta inexistente");
            sonIguales(404, docente.get("/solicitudes/SOL-2026-9999").statusCode(), "folio inexistente");
            sonIguales(404, docente.get("/solicitudes/../../etc").statusCode(), "folio con formato inválido");
            sonIguales(405, docente.postCrudo("/salud", "").statusCode(), "método no permitido");
            esVerdadero(Navegador.peticionCruda(puerto, "GET /solicitudes?estado=%zz HTTP/1.1").startsWith("HTTP/1.1 400"),
                    "codificación inválida responde 400");
            sonIguales(413, docente.postCrudo("/solicitudes", "descripcion=" + "a".repeat(70_000)).statusCode(), "cuerpo > 64 KiB");
            esVerdadero(!noExiste.body().contains("Exception") && !noExiste.body().contains("at sigsop."), "sin trazas internas");
            sonIguales(404, docente.get("/recursos/../sigsop-version.properties").statusCode(), "sin acceso a archivos fuera de /web");
        });

        v.prueba("CP-47", "La pantalla de detalle ofrece solo las acciones válidas para cada estado y rol (regresión de State, T-03)", () -> {
            Navegador coordinacion = sesion(puerto, "coordinacion", "Coord2026");
            sonIguales("asignar comentario", acciones(coordinacion, "SOL-2026-0005"), "coordinación en Registrada");
            for (String folio : new String[] {"SOL-2026-0002", "SOL-2026-0003", "SOL-2026-0004"}) {
                sonIguales("asignar comentario cerrar", acciones(coordinacion, folio), "coordinación en " + folio);
            }
            sonIguales("", acciones(coordinacion, "SOL-2026-0001"), "coordinación en Cerrada");
            contiene(coordinacion.get("/solicitudes/SOL-2026-0001").body(), "no admite más cambios", "nota de cerrada");
            Navegador tecnico1 = sesion(puerto, "tecnico1", "Tecnico2026");
            Navegador tecnico2 = sesion(puerto, "tecnico2", "Tecnico2026");
            sonIguales("estado:EN_ESPERA comentario cerrar", acciones(tecnico2, "SOL-2026-0002"), "técnico en En atención");
            sonIguales("estado:EN_ATENCION comentario cerrar", acciones(tecnico1, "SOL-2026-0003"), "técnico en En espera");
            sonIguales("estado:EN_ATENCION comentario cerrar", acciones(tecnico2, "SOL-2026-0004"), "técnico en Asignada");
        });

        v.prueba("CP-39", "La sesión expira tras 30 minutos de inactividad (RNF-03)", () -> {
            Navegador alumno = sesion(puerto, "alumno1", "Usuario2026");
            sonIguales(200, alumno.get("/").statusCode(), "sesión activa");
            reloj.avanzarMinutos(29);
            sonIguales(200, alumno.get("/").statusCode(), "29 minutos: sigue activa y se renueva");
            reloj.avanzarMinutos(31);
            sonIguales(303, alumno.get("/").statusCode(), "31 minutos sin actividad: expira");
        });

        v.prueba("CP-40", "El coordinador exporta el reporte filtrado a CSV (RF-08)", () -> {
            Navegador coordinacion = sesion(puerto, "coordinacion", "Coord2026");
            HttpResponse<String> pagina = coordinacion.get("/reportes?laboratorio=2");
            sonIguales(200, pagina.statusCode(), "reporte");
            contiene(pagina.body(), "SOL-2026-0004", "incluye solicitudes del laboratorio 2");
            esVerdadero(!pagina.body().contains(">SOL-2026-0003<"), "excluye las de otros laboratorios");
            HttpResponse<String> csv = coordinacion.get("/reportes/exportar.csv?laboratorio=2");
            sonIguales(200, csv.statusCode(), "descarga");
            esVerdadero(csv.headers().firstValue("Content-Type").orElse("").startsWith("text/csv"), "tipo CSV");
            esVerdadero(csv.headers().firstValue("Content-Disposition").orElse("").startsWith("attachment"), "descarga como archivo");
            contiene(csv.body(), "SOL-2026-0004", "contenido");
            sonIguales(303, coordinacion.get("/reportes?desde=2026-12-10&hasta=2026-12-01").statusCode(), "rango de fechas inválido");
        });
    }

    /** Resume las acciones (formularios) que ofrece la pantalla de detalle de una solicitud. */
    private static String acciones(Navegador n, String folio) throws Exception {
        String html = n.get("/solicitudes/" + folio).body();
        StringBuilder r = new StringBuilder();
        for (String accion : new String[] {"asignar", "estado", "comentario", "cerrar"}) {
            if (html.contains("action=\"/solicitudes/" + folio + "/" + accion + "\"")) {
                r.append(' ').append(accion);
                if ("estado".equals(accion)) {
                    Matcher m = Pattern.compile("name=\"estado\" value=\"(\\w+)\"").matcher(html);
                    r.append(':').append(m.find() ? m.group(1) : "?");
                }
            }
        }
        return r.toString().strip();
    }

    /** Busca en la lista de usuarios el id de una cuenta a partir de su nombre de usuario. */
    private static String idDeUsuario(Navegador admin, String nombreUsuario) throws Exception {
        for (String fila : admin.get("/admin/usuarios").body().split("<tr")) {
            Matcher m = Pattern.compile("/admin/usuarios/(\\d+)").matcher(fila);
            if (fila.contains(nombreUsuario) && m.find()) {
                return m.group(1);
            }
        }
        throw new AssertionError("No se encontró el usuario " + nombreUsuario);
    }

    private static Navegador sesion(int puerto, String usuario, String contrasena) throws Exception {
        Navegador n = new Navegador(puerto);
        HttpResponse<String> r = n.iniciarSesion(usuario, contrasena);
        sonIguales(303, r.statusCode(), "inicio de sesión de " + usuario);
        return n;
    }

    private static String destinoTrasEntrar(int puerto, String destino) throws Exception {
        Navegador n = new Navegador(puerto);
        n.get("/login");
        HttpResponse<String> r = n.post("/login", Map.of("usuario", "docente1", "contrasena", "Usuario2026", "destino", destino));
        sonIguales(303, r.statusCode(), "inicio de sesión");
        return r.headers().firstValue("Location").orElse("");
    }

    private static Map<String, String> datosValidos(String descripcion) {
        Map<String, String> d = new LinkedHashMap<>();
        d.put("laboratorio", "1");
        d.put("equipo", "1");
        d.put("tipoFalla", "4");
        d.put("descripcion", descripcion);
        d.put("impacto", "no");
        d.put("decision", "distinta");
        return d;
    }

    private static String folio(String ubicacion) {
        Matcher m = FOLIO.matcher(ubicacion);
        if (!m.find()) {
            throw new AssertionError("Sin folio en " + ubicacion);
        }
        return m.group(1);
    }
}
