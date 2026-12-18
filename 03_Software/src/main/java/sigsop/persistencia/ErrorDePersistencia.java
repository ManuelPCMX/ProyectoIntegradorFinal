package sigsop.persistencia;

/** La base de datos no pudo completar una operación o contiene un dato que el dominio no reconoce. */
public final class ErrorDePersistencia extends RuntimeException {

    private static final long serialVersionUID = 1L;

    /**
     * Crea el error.
     *
     * @param mensaje qué se intentaba hacer
     * @param causa   error original (puede ser {@code null})
     */
    public ErrorDePersistencia(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}
