package sigsop.dominio;

/** El usuario no tiene permiso para la operación o el recurso (RNF-03). */
public final class AccesoDenegado extends RuntimeException {

    private static final long serialVersionUID = 1L;

    /**
     * Crea el error.
     *
     * @param mensaje explicación (no revela datos del recurso)
     */
    public AccesoDenegado(String mensaje) {
        super(mensaje);
    }
}
