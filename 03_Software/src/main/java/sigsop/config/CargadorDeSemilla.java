package sigsop.config;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/**
 * Copia los datos semilla (ficticios) incluidos en el JAR al directorio de datos la
 * primera vez que se ejecuta la aplicación, para que el sistema pueda evaluarse sin
 * configuración adicional. Nunca sobrescribe datos existentes.
 */
public final class CargadorDeSemilla {

    /** Tablas que forman la semilla. */
    public static final List<String> TABLAS = List.of("usuarios.tsv", "laboratorios.tsv", "equipos.tsv",
            "tipos_falla.tsv", "solicitudes.tsv", "historial.tsv", "vinculaciones.tsv", "notificaciones.tsv");

    private CargadorDeSemilla() {
    }

    /**
     * Carga la semilla si el directorio no contiene usuarios.
     *
     * @param directorio directorio de datos
     * @return {@code true} si se cargó la semilla
     */
    public static boolean cargarSiEstaVacio(Path directorio) {
        if (Files.exists(directorio.resolve("usuarios.tsv"))) {
            return false;
        }
        try {
            Files.createDirectories(directorio);
            for (String tabla : TABLAS) {
                try (InputStream entrada = CargadorDeSemilla.class.getResourceAsStream("/semilla/" + tabla)) {
                    if (entrada != null) {
                        Files.copy(entrada, directorio.resolve(tabla));
                    }
                }
            }
            return true;
        } catch (IOException e) {
            throw new UncheckedIOException("No se pudo cargar la semilla en " + directorio, e);
        }
    }
}
