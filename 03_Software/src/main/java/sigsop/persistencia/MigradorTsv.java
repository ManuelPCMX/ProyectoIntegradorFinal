package sigsop.persistencia;

import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;

/**
 * Pasa los datos entre los archivos TSV de las versiones 1.0.x y la base de datos.
 * Importar sirve para actualizar; exportar, para volver a una versión 1.0.x sin perder
 * lo capturado.
 */
public final class MigradorTsv {

    /** Tabla con las columnas de los archivos 1.0.x, en el mismo orden. */
    private record Tabla(String nombre, String... columnas) {
        boolean tieneId() {
            return "id".equals(columnas[0]);
        }

        ArchivoTabular archivo(Path directorio) {
            return new ArchivoTabular(directorio.resolve(nombre + ".tsv"), columnas);
        }
    }

    /** Las tablas siguen el orden que exigen las claves foráneas. */
    private static final List<Tabla> TABLAS = List.of(
            new Tabla("usuarios", "id", "usuario", "nombre", "correo", "rol", "hash_contrasena", "activo",
                    "intentos_fallidos", "bloqueado_hasta"),
            new Tabla("laboratorios", "id", "nombre", "ubicacion", "activo"),
            new Tabla("equipos", "id", "laboratorio_id", "codigo", "descripcion", "activo"),
            new Tabla("tipos_falla", "id", "nombre", "activo"),
            new Tabla("solicitudes", "folio", "solicitante_id", "laboratorio_id", "equipo_id", "tipo_falla_id",
                    "descripcion", "afecta_servicio", "prioridad", "estado", "tecnico_id", "fecha_registro",
                    "fecha_asignacion", "fecha_cierre", "solucion", "cerrada_por_id"),
            new Tabla("historial", "id", "folio", "fecha", "autor_id", "tipo", "estado_anterior", "estado_nuevo", "detalle"),
            new Tabla("vinculaciones", "folio", "usuario_id", "fecha"),
            new Tabla("notificaciones", "id", "usuario_id", "folio", "fecha", "asunto", "mensaje", "leida"));

    private MigradorTsv() {
    }

    /**
     * Indica si un directorio contiene datos de una versión 1.0.x.
     *
     * @param directorio directorio de datos
     * @return {@code true} si existe la tabla de usuarios en TSV
     */
    public static boolean hayDatos(Path directorio) {
        return Files.exists(directorio.resolve("usuarios.tsv"));
    }

    /**
     * Copia los archivos TSV a una base vacía en una sola transacción. No modifica los archivos.
     *
     * @param directorio directorio con los TSV
     * @param bd         base con el esquema creado y sin datos
     * @return filas copiadas
     * @throws ErrorDePersistencia si un dato no cumple las reglas de la base; no se copia nada
     */
    public static int importar(Path directorio, BaseDeDatos bd) {
        // Los contadores se ajustan antes: ALTER TABLE terminaría la transacción de la copia.
        for (Tabla t : TABLAS) {
            if (t.tieneId()) {
                bd.actualizar("ALTER TABLE " + t.nombre() + " ALTER COLUMN id RESTART WITH " + (mayorId(directorio, t) + 1));
            }
        }
        return bd.ejecutar(() -> TABLAS.stream().mapToInt(t -> importarTabla(directorio, bd, t)).sum());
    }

    /**
     * Escribe el contenido de la base en archivos TSV con el formato de la versión 1.0.1.
     * Reemplaza los que existan.
     *
     * @param bd         base de datos
     * @param directorio directorio de destino
     * @return filas escritas
     */
    public static int exportar(BaseDeDatos bd, Path directorio) {
        return bd.ejecutar(() -> {
            int total = 0;
            for (Tabla t : TABLAS) {
                List<String[]> filas = bd.consultar("SELECT " + String.join(", ", t.columnas()) + " FROM " + t.nombre()
                        + " ORDER BY 1, 2", r -> celdas(r, t.columnas()));
                t.archivo(directorio).escribir(filas);
                total += filas.size();
            }
            return total;
        });
    }

    private static long mayorId(Path directorio, Tabla t) {
        try {
            return t.archivo(directorio).leer().stream().mapToLong(f -> numero(f[0])).max().orElse(0);
        } catch (ErrorDePersistencia e) {
            throw new ErrorDePersistencia("No se pudo migrar " + t.nombre() + ".tsv: " + e.getMessage()
                    + " No se copió nada y los archivos siguen intactos.", e);
        }
    }

    private static long numero(String celda) {
        try {
            return Long.parseLong(celda);
        } catch (NumberFormatException e) {
            throw new ErrorDePersistencia("«" + celda + "» no es un número.", e);
        }
    }

    private static int importarTabla(Path directorio, BaseDeDatos bd, Tabla t) {
        String sql = "INSERT INTO " + t.nombre() + " (" + String.join(", ", t.columnas()) + ") VALUES ("
                + String.join(", ", Collections.nCopies(t.columnas().length, "?")) + ")";
        int numero = 0;
        for (String[] fila : t.archivo(directorio).leer()) {
            numero++;
            try {
                Object[] valores = new Object[fila.length];
                for (int i = 0; i < fila.length; i++) {
                    valores[i] = valor(t.columnas()[i], fila[i]);
                }
                bd.actualizar(sql, valores);
            } catch (RuntimeException e) {
                Throwable causa = e.getCause() instanceof SQLException rechazo ? rechazo : e;
                throw new ErrorDePersistencia("No se pudo migrar la fila " + numero + " de " + t.nombre() + ".tsv: "
                        + causa.getMessage() + " No se copió nada y los archivos siguen intactos.", e);
            }
        }
        return numero;
    }

    private static Object valor(String columna, String celda) {
        if (esBooleano(columna)) {
            return "1".equals(celda);
        }
        if ("intentos_fallidos".equals(columna)) {
            return celda == null ? 0L : numero(celda);
        }
        if (celda == null) {
            return null;
        }
        if ("id".equals(columna) || columna.endsWith("_id")) {
            return numero(celda);
        }
        return esFecha(columna) ? LocalDateTime.parse(celda) : celda;
    }

    private static String[] celdas(ResultSet r, String... columnas) throws SQLException {
        String[] celdas = new String[columnas.length];
        for (int i = 0; i < columnas.length; i++) {
            if (esBooleano(columnas[i])) {
                celdas[i] = r.getBoolean(i + 1) ? "1" : "0";
            } else if (esFecha(columnas[i])) {
                LocalDateTime fecha = r.getObject(i + 1, LocalDateTime.class);
                celdas[i] = fecha == null ? null : fecha.toString();
            } else {
                celdas[i] = r.getString(i + 1);
            }
        }
        return celdas;
    }

    private static boolean esBooleano(String columna) {
        return "activo".equals(columna) || "afecta_servicio".equals(columna) || "leida".equals(columna);
    }

    private static boolean esFecha(String columna) {
        return columna.startsWith("fecha") || "bloqueado_hasta".equals(columna);
    }
}
