package sigsop.servicios;

/** Utilidades de validación de textos capturados por el usuario. */
final class Textos {

    private Textos() {
    }

    /** Elimina espacios al inicio y al final; {@code null} se convierte en cadena vacía. */
    static String limpiar(String valor) {
        return valor == null ? "" : valor.strip();
    }

    static boolean vacio(String valor) {
        return limpiar(valor).isEmpty();
    }

    /** Convierte a número positivo o devuelve {@code null} si no es válido. */
    static Long aId(String valor) {
        try {
            long id = Long.parseLong(limpiar(valor));
            return id > 0 ? id : null;
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
