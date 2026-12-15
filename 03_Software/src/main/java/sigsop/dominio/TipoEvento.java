package sigsop.dominio;

/** Tipos de evento que se registran en el historial de una solicitud. */
public enum TipoEvento {
    /** Alta de la solicitud. */
    REGISTRO("Registro"),
    /** Primera asignación a un técnico. */
    ASIGNACION("Asignación"),
    /** Cambio de técnico responsable (solo coordinador, RN-02). */
    REASIGNACION("Reasignación"),
    /** Cambio de estado por el técnico. */
    CAMBIO_ESTADO("Cambio de estado"),
    /** Comentario de avance. */
    COMENTARIO("Comentario"),
    /** Cierre con solución (RN-04). */
    CIERRE("Cierre"),
    /** Otro usuario indicó que reporta la misma falla (RF-02). */
    VINCULACION("Vinculación");

    private final String etiqueta;

    TipoEvento(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    /**
     * Nombre legible del evento.
     *
     * @return etiqueta en español
     */
    public String etiqueta() {
        return etiqueta;
    }
}
