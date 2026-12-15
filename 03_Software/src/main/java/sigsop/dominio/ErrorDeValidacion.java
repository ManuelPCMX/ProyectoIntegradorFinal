package sigsop.dominio;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Error de datos de entrada: indica qué campos son inválidos y por qué, para que la
 * interfaz muestre cada error junto a su campo y conserve los datos capturados.
 */
public final class ErrorDeValidacion extends RuntimeException {

    private static final long serialVersionUID = 1L;

    /** Errores por campo (campo → mensaje), en el orden del formulario. */
    private final LinkedHashMap<String, String> errores;

    /**
     * Crea el error.
     *
     * @param errores errores por campo (no vacío)
     */
    public ErrorDeValidacion(Map<String, String> errores) {
        super("Datos inválidos: " + String.join(", ", errores.keySet()));
        this.errores = new LinkedHashMap<>(errores);
    }

    /**
     * Crea el error de un único campo.
     *
     * @param campo   nombre del campo
     * @param mensaje explicación
     * @return el error
     */
    public static ErrorDeValidacion de(String campo, String mensaje) {
        return new ErrorDeValidacion(Map.of(campo, mensaje));
    }

    /** @return errores por campo (solo lectura) */
    public Map<String, String> getErrores() {
        return Collections.unmodifiableMap(errores);
    }
}
