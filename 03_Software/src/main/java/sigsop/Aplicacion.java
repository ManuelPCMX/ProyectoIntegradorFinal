package sigsop;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.time.Clock;
import java.util.logging.Logger;
import sigsop.config.Configuracion;
import sigsop.config.Contenedor;
import sigsop.config.InformacionDeVersion;
import sigsop.servicios.CifradorDeContrasenas;
import sigsop.web.GestorDeSesiones;
import sigsop.web.Rutas;
import sigsop.web.ServidorWeb;

/**
 * Punto de entrada de SIGSOP-Lab (Sistema de Gestión de Solicitudes de Soporte
 * Técnico de Laboratorios de Informática).
 *
 * <ul>
 *   <li>Sin argumentos: inicia el servidor web con {@code config/sigsop.properties}
 *       (si existe) y las variables de entorno {@code SIGSOP_*}.</li>
 *   <li>{@code --config=RUTA}: usa otro archivo de configuración.</li>
 *   <li>{@code --version}: muestra la versión.</li>
 *   <li>{@code --hash}: lee una contraseña de la entrada estándar y muestra su hash
 *       PBKDF2 (para preparar datos semilla sin guardar contraseñas en claro).</li>
 * </ul>
 */
public final class Aplicacion {

    private static final Logger REGISTRO = Logger.getLogger(Aplicacion.class.getName());

    private Aplicacion() {
    }

    /**
     * Inicia la aplicación.
     *
     * @param argumentos argumentos de línea de comandos
     * @throws IOException si el puerto no está disponible o no se puede leer la entrada
     */
    public static void main(String[] argumentos) throws IOException {
        System.setProperty("java.util.logging.SimpleFormatter.format", "%1$tF %1$tT %4$-7s %3$s · %5$s%6$s%n");
        Path archivoConfig = Path.of("config", "sigsop.properties");
        for (String a : argumentos) {
            if ("--version".equals(a)) {
                System.out.println("SIGSOP-Lab " + InformacionDeVersion.version());
                return;
            }
            if ("--hash".equals(a)) {
                BufferedReader entrada = new BufferedReader(new InputStreamReader(System.in, StandardCharsets.UTF_8));
                String contrasena = entrada.readLine();
                System.out.println(new CifradorDeContrasenas(CifradorDeContrasenas.ITERACIONES_RECOMENDADAS)
                        .cifrar(contrasena == null ? "" : contrasena.strip()));
                return;
            }
            if (a.startsWith("--config=")) {
                archivoConfig = Path.of(a.substring("--config=".length()));
            }
        }
        ServidorWeb servidor = iniciar(Configuracion.cargar(archivoConfig), Clock.systemDefaultZone());
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            REGISTRO.info("Deteniendo SIGSOP-Lab...");
            servidor.detener();
        }, "detener-sigsop"));
    }

    /**
     * Construye los servicios e inicia el servidor web.
     *
     * @param configuracion configuración
     * @param reloj         reloj
     * @return servidor iniciado
     * @throws IOException si el puerto no está disponible
     */
    public static ServidorWeb iniciar(Configuracion configuracion, Clock reloj) throws IOException {
        Contenedor contenedor = new Contenedor(configuracion, reloj);
        GestorDeSesiones sesiones = new GestorDeSesiones(configuracion.entero("sesion.minutosInactividad"), reloj);
        ServidorWeb servidor = new ServidorWeb(contenedor, configuracion.texto("servidor.host"), configuracion.entero("servidor.puerto"),
                configuracion.entero("servidor.hilos"), sesiones, Rutas.crear(contenedor, sesiones, reloj));
        servidor.iniciar();
        REGISTRO.info(() -> "SIGSOP-Lab " + InformacionDeVersion.version() + " escuchando en http://"
                + configuracion.texto("servidor.host") + ":" + servidor.puerto() + "/ · datos en "
                + configuracion.directorioDeDatos().toAbsolutePath());
        return servidor;
    }
}
