package sigsop.persistencia;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Archivo de texto tabular (valores separados por tabulador, UTF-8) que actúa como
 * tabla del modelo físico de datos. La primera línea contiene los nombres de las
 * columnas. Los tabuladores, saltos de línea y barras invertidas de los valores se
 * escapan; el valor vacío representa {@code null}.
 *
 * <p>La reescritura completa es atómica: se escribe un archivo temporal y se
 * reemplaza el original, de modo que una falla a mitad de la escritura no deja la
 * tabla corrupta.</p>
 */
public final class ArchivoTabular {

    private final Path ruta;
    private final String[] columnas;

    /**
     * Crea el acceso a una tabla.
     *
     * @param ruta     ruta del archivo .tsv
     * @param columnas nombres de las columnas (encabezado)
     */
    public ArchivoTabular(Path ruta, String... columnas) {
        this.ruta = ruta;
        this.columnas = columnas.clone();
    }

    /**
     * Lee todas las filas (sin el encabezado). Si el archivo no existe, devuelve una lista vacía.
     *
     * @return filas con tantas columnas como el encabezado
     */
    public List<String[]> leer() {
        if (!Files.exists(ruta)) {
            return new ArrayList<>();
        }
        try {
            List<String> lineas = Files.readAllLines(ruta, StandardCharsets.UTF_8);
            List<String[]> filas = new ArrayList<>();
            for (int i = 1; i < lineas.size(); i++) {
                String linea = lineas.get(i);
                if (linea.isBlank()) {
                    continue;
                }
                String[] crudas = linea.split("\t", -1);
                String[] fila = new String[columnas.length];
                for (int c = 0; c < columnas.length; c++) {
                    fila[c] = c < crudas.length ? desescapar(crudas[c]) : null;
                }
                filas.add(fila);
            }
            return filas;
        } catch (IOException e) {
            throw new UncheckedIOException("No se pudo leer " + ruta, e);
        }
    }

    /**
     * Reescribe la tabla completa de forma atómica.
     *
     * @param filas filas a guardar
     */
    public void escribir(List<String[]> filas) {
        StringBuilder texto = new StringBuilder(String.join("\t", columnas)).append('\n');
        for (String[] fila : filas) {
            texto.append(linea(fila)).append('\n');
        }
        try {
            crearDirectorio();
            Path temporal = ruta.resolveSibling(ruta.getFileName() + ".tmp");
            Files.writeString(temporal, texto, StandardCharsets.UTF_8);
            try {
                Files.move(temporal, ruta, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException e) {
                Files.move(temporal, ruta, StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException e) {
            throw new UncheckedIOException("No se pudo escribir " + ruta, e);
        }
    }

    /**
     * Agrega una fila al final sin reescribir la tabla (para tablas de solo inserción como el historial).
     *
     * @param fila fila a agregar
     */
    public void agregar(String[] fila) {
        try {
            crearDirectorio();
            if (!Files.exists(ruta)) {
                Files.writeString(ruta, String.join("\t", columnas) + "\n", StandardCharsets.UTF_8);
            }
            Files.writeString(ruta, linea(fila) + "\n", StandardCharsets.UTF_8, StandardOpenOption.APPEND);
        } catch (IOException e) {
            throw new UncheckedIOException("No se pudo agregar a " + ruta, e);
        }
    }

    /** @return ruta del archivo */
    public Path getRuta() {
        return ruta;
    }

    /** @return copia de los nombres de columna */
    public String[] getColumnas() {
        return Arrays.copyOf(columnas, columnas.length);
    }

    private void crearDirectorio() throws IOException {
        if (ruta.getParent() != null) {
            Files.createDirectories(ruta.getParent());
        }
    }

    private String linea(String[] fila) {
        if (fila.length != columnas.length) {
            throw new IllegalArgumentException("La fila tiene " + fila.length + " columnas y la tabla "
                    + columnas.length + " (" + ruta.getFileName() + ")");
        }
        StringBuilder linea = new StringBuilder();
        for (int c = 0; c < fila.length; c++) {
            if (c > 0) {
                linea.append('\t');
            }
            linea.append(escapar(fila[c]));
        }
        return linea.toString();
    }

    /**
     * Escapa un valor para guardarlo en una celda.
     *
     * @param valor valor (puede ser {@code null})
     * @return valor escapado ({@code null} se guarda vacío)
     */
    static String escapar(String valor) {
        if (valor == null) {
            return "";
        }
        return valor.replace("\\", "\\\\").replace("\t", "\\t").replace("\r", "\\r").replace("\n", "\\n");
    }

    /**
     * Revierte {@link #escapar(String)}.
     *
     * @param celda contenido de la celda
     * @return valor original ({@code null} si la celda está vacía)
     */
    static String desescapar(String celda) {
        if (celda.isEmpty()) {
            return null;
        }
        StringBuilder valor = new StringBuilder(celda.length());
        for (int i = 0; i < celda.length(); i++) {
            char c = celda.charAt(i);
            if (c == '\\' && i + 1 < celda.length()) {
                char siguiente = celda.charAt(++i);
                switch (siguiente) {
                    case 't' -> valor.append('\t');
                    case 'n' -> valor.append('\n');
                    case 'r' -> valor.append('\r');
                    default -> valor.append(siguiente);
                }
            } else {
                valor.append(c);
            }
        }
        return valor.toString();
    }
}
