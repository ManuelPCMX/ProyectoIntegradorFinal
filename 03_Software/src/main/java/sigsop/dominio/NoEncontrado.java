package sigsop.dominio;

/** El recurso solicitado no existe. */
public final class NoEncontrado extends RuntimeException {

    private static final long serialVersionUID = 1L;

    /**
     * Crea el error.
     *
     * @param mensaje explicación
     */
    public NoEncontrado(String mensaje) {
        super(mensaje);
    }
}
