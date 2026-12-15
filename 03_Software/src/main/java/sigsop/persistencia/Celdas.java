package sigsop.persistencia;

import java.time.LocalDateTime;

/** Conversión entre valores del dominio y celdas de texto de las tablas. */
final class Celdas {

    private Celdas() {
    }

    static String texto(Object valor) {
        return valor == null ? null : valor.toString();
    }

    static String booleano(boolean valor) {
        return valor ? "1" : "0";
    }

    static boolean aBooleano(String celda) {
        return "1".equals(celda) || "true".equalsIgnoreCase(celda);
    }

    static long aLong(String celda) {
        return Long.parseLong(celda);
    }

    static Long aLongOpcional(String celda) {
        return celda == null ? null : Long.valueOf(celda);
    }

    static int aEntero(String celda) {
        return celda == null ? 0 : Integer.parseInt(celda);
    }

    static LocalDateTime aFecha(String celda) {
        return celda == null ? null : LocalDateTime.parse(celda);
    }

    static <E extends Enum<E>> E aEnum(Class<E> tipo, String celda) {
        return celda == null ? null : Enum.valueOf(tipo, celda);
    }
}
