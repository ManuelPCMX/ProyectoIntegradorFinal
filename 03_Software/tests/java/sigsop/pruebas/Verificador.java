package sigsop.pruebas;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Mini marco de pruebas automatizadas escrito en Java puro (sin JUnit), para que
 * el proyecto se construya y se pruebe solo con el JDK, igual que en las
 * prácticas de patrones del curso.
 *
 * <p>Cada caso se identifica con el código del caso de prueba documentado en el
 * registro de calidad (por ejemplo {@code CP-01}). Al terminar se puede escribir
 * un reporte TSV (identificador, tipo, nombre, resultado, detalle, milisegundos)
 * que el pipeline publica como evidencia.</p>
 */
public final class Verificador {

    /** Resultado de un caso de prueba ejecutado. */
    public record Resultado(String id, String tipo, String nombre, boolean aprobado, String detalle, long milisegundos) { }

    private final List<Resultado> resultados = new ArrayList<>();
    private String tipoActual = "Unitaria";

    /**
     * Imprime el encabezado de un grupo de pruebas y fija su tipo.
     *
     * @param nombre nombre del grupo
     * @param tipo   tipo de prueba (Unitaria, Integración, Funcional, Seguridad...)
     */
    public void grupo(String nombre, String tipo) {
        this.tipoActual = tipo;
        System.out.println();
        System.out.println("== " + nombre + " (" + tipo + ") ==");
    }

    /**
     * Ejecuta un caso de prueba. Si el cuerpo lanza cualquier error, se marca como fallido.
     *
     * @param id     identificador del caso (CP-xx) o subcaso (CP-xx.y)
     * @param nombre comportamiento esperado
     * @param cuerpo código de la prueba
     */
    public void prueba(String id, String nombre, CuerpoDePrueba cuerpo) {
        long inicio = System.nanoTime();
        try {
            cuerpo.ejecutar();
            long ms = (System.nanoTime() - inicio) / 1_000_000;
            resultados.add(new Resultado(id, tipoActual, nombre, true, "", ms));
            System.out.printf("  [OK]    %-8s %s (%d ms)%n", id, nombre, ms);
        } catch (Throwable error) {
            long ms = (System.nanoTime() - inicio) / 1_000_000;
            String detalle = error.getClass().getSimpleName() + ": " + error.getMessage();
            resultados.add(new Resultado(id, tipoActual, nombre, false, detalle, ms));
            System.out.printf("  [FALLO] %-8s %s -> %s%n", id, nombre, detalle);
        }
    }

    /**
     * Imprime el resumen y, si se indicó la propiedad {@code sigsop.reporte}, escribe el TSV.
     *
     * @return {@code true} si todas las pruebas pasaron
     */
    public boolean finalizar() {
        long aprobadas = resultados.stream().filter(Resultado::aprobado).count();
        long fallidas = resultados.size() - aprobadas;
        System.out.println();
        System.out.println("-".repeat(70));
        System.out.printf("Pruebas ejecutadas: %d · aprobadas: %d · fallidas: %d%n", resultados.size(), aprobadas, fallidas);
        resultados.stream().filter(r -> !r.aprobado())
                .forEach(r -> System.out.println("  FALLÓ " + r.id() + " · " + r.nombre() + " -> " + r.detalle()));
        System.out.println("-".repeat(70));
        escribirReporte();
        return fallidas == 0;
    }

    private void escribirReporte() {
        String ruta = System.getProperty("sigsop.reporte");
        if (ruta == null || ruta.isBlank()) {
            return;
        }
        StringBuilder tsv = new StringBuilder("id\ttipo\tnombre\tresultado\tdetalle\tms\n");
        for (Resultado r : resultados) {
            tsv.append(r.id()).append('\t').append(r.tipo()).append('\t').append(r.nombre()).append('\t')
               .append(r.aprobado() ? "Aprobada" : "Fallida").append('\t')
               .append(r.detalle().replace('\t', ' ').replace('\n', ' ')).append('\t').append(r.milisegundos()).append('\n');
        }
        try {
            Path destino = Path.of(ruta);
            if (destino.getParent() != null) {
                Files.createDirectories(destino.getParent());
            }
            Files.writeString(destino, tsv.toString(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            System.out.println("No se pudo escribir el reporte de pruebas: " + e.getMessage());
        }
    }

    // ------------------------------------------------------------------ aserciones

    /** Cuerpo de una prueba que puede lanzar excepciones verificadas. */
    @FunctionalInterface
    public interface CuerpoDePrueba {
        /**
         * Ejecuta el cuerpo de la prueba.
         *
         * @throws Exception si la prueba falla o hay un error inesperado
         */
        void ejecutar() throws Exception;
    }

    /**
     * Verifica que la condición sea verdadera.
     *
     * @param condicion condición evaluada
     * @param mensaje   explicación si falla
     */
    public static void esVerdadero(boolean condicion, String mensaje) {
        if (!condicion) {
            throw new AssertionError(mensaje);
        }
    }

    /**
     * Verifica que dos valores sean iguales.
     *
     * @param esperado valor esperado
     * @param obtenido valor obtenido
     * @param mensaje  explicación si falla
     */
    public static void sonIguales(Object esperado, Object obtenido, String mensaje) {
        if (!Objects.equals(esperado, obtenido)) {
            throw new AssertionError(mensaje + " (esperado: " + esperado + ", obtenido: " + obtenido + ")");
        }
    }

    /**
     * Verifica que el texto contenga un fragmento.
     *
     * @param texto     texto evaluado
     * @param fragmento fragmento esperado
     * @param mensaje   explicación si falla
     */
    public static void contiene(String texto, String fragmento, String mensaje) {
        if (texto == null || !texto.contains(fragmento)) {
            throw new AssertionError(mensaje + " (no se encontró «" + fragmento + "»)");
        }
    }

    /**
     * Verifica que el código lance una excepción del tipo indicado y la devuelve.
     *
     * @param tipo   clase de la excepción esperada
     * @param cuerpo código que debe fallar
     * @param <T>    tipo de la excepción
     * @return la excepción lanzada
     */
    public static <T extends Throwable> T lanza(Class<T> tipo, CuerpoDePrueba cuerpo) {
        try {
            cuerpo.ejecutar();
        } catch (Throwable error) {
            if (tipo.isInstance(error)) {
                return tipo.cast(error);
            }
            throw new AssertionError("Se esperaba " + tipo.getSimpleName() + " pero se lanzó "
                    + error.getClass().getSimpleName() + ": " + error.getMessage(), error);
        }
        throw new AssertionError("Se esperaba " + tipo.getSimpleName() + " y no se lanzó ninguna excepción");
    }
}
