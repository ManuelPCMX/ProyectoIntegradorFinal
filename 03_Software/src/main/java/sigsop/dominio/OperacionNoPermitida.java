package sigsop.dominio;

/**
 * La operación viola una regla de negocio o una transición de estado, por ejemplo
 * cerrar una solicitud ya cerrada o reasignar siendo técnico (RN-02).
 */
public final class OperacionNoPermitida extends RuntimeException {

    private static final long serialVersionUID = 1L;

    /**
     * Crea el error.
     *
     * @param mensaje explicación para el usuario
     */
    public OperacionNoPermitida(String mensaje) {
        super(mensaje);
    }
}
