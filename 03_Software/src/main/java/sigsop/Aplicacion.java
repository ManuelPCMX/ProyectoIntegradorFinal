package sigsop;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import sigsop.config.InformacionDeVersion;
import sigsop.servicios.CifradorDeContrasenas;

/**
 * Punto de entrada de SIGSOP-Lab (Sistema de Gestión de Solicitudes de Soporte
 * Técnico de Laboratorios de Informática).
 *
 * <ul>
 *   <li>{@code --version}: muestra la versión.</li>
 *   <li>{@code --hash}: lee una contraseña de la entrada estándar y muestra su hash
 *       PBKDF2 (para preparar datos semilla sin guardar contraseñas en claro).</li>
 * </ul>
 */
public final class Aplicacion {

    private Aplicacion() {
    }

    /**
     * Inicia la aplicación.
     *
     * @param argumentos argumentos de línea de comandos
     * @throws IOException si no se puede leer la entrada estándar
     */
    public static void main(String[] argumentos) throws IOException {
        if (argumentos.length > 0 && "--hash".equals(argumentos[0])) {
            BufferedReader entrada = new BufferedReader(new InputStreamReader(System.in, StandardCharsets.UTF_8));
            String contrasena = entrada.readLine();
            System.out.println(new CifradorDeContrasenas(CifradorDeContrasenas.ITERACIONES_RECOMENDADAS)
                    .cifrar(contrasena == null ? "" : contrasena.strip()));
            return;
        }
        System.out.println("SIGSOP-Lab " + InformacionDeVersion.version());
    }
}
