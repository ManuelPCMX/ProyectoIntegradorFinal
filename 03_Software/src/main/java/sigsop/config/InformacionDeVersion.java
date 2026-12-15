package sigsop.config;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/**
 * Obtiene la versión de SIGSOP-Lab escrita en el classpath durante la construcción
 * ({@code sigsop-version.properties}, generado desde el archivo {@code VERSION}).
 * La versión se muestra en la interfaz y en el punto de salud, lo que permite comprobar
 * qué versión está desplegada (operación y rollback).
 */
public final class InformacionDeVersion {

    private InformacionDeVersion() {
    }

    /**
     * Devuelve la versión del producto.
     *
     * @return versión semántica (por ejemplo «1.0.0») o «desarrollo» si no se construyó con el script
     */
    public static String version() {
        try (InputStream entrada = InformacionDeVersion.class.getResourceAsStream("/sigsop-version.properties")) {
            if (entrada == null) {
                return "desarrollo";
            }
            Properties propiedades = new Properties();
            propiedades.load(entrada);
            return propiedades.getProperty("version", "desarrollo").trim();
        } catch (IOException e) {
            return "desarrollo";
        }
    }
}
