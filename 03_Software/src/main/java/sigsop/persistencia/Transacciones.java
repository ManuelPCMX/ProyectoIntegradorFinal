package sigsop.persistencia;

import java.util.function.Supplier;

/**
 * Agrupa varias escrituras en una sola transacción: se guardan todas o ninguna. Los
 * servicios la usan sin saber qué medio de almacenamiento hay detrás.
 */
public interface Transacciones {

    /** Para los repositorios en memoria: ejecuta el trabajo sin transacción. */
    Transacciones SIN_TRANSACCION = new Transacciones() {
        @Override
        public <T> T ejecutar(Supplier<T> trabajo) {
            return trabajo.get();
        }
    };

    /**
     * Ejecuta el trabajo en una transacción. Si termina con una excepción, se deshace.
     * Una llamada dentro de otra participa en la misma transacción.
     *
     * @param <T>     tipo del resultado
     * @param trabajo lecturas y escrituras que deben completarse juntas
     * @return resultado del trabajo
     */
    <T> T ejecutar(Supplier<T> trabajo);

    /**
     * Variante sin resultado.
     *
     * @param trabajo lecturas y escrituras que deben completarse juntas
     */
    default void realizar(Runnable trabajo) {
        ejecutar(() -> {
            trabajo.run();
            return null;
        });
    }
}
