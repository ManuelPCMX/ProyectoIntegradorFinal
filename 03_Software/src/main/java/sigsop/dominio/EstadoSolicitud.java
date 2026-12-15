package sigsop.dominio;

/** Estados de una solicitud (SRS, figura 5). */
public enum EstadoSolicitud {
    /** Recién registrada, pendiente de asignación. */
    REGISTRADA("Registrada"),
    /** Asignada a un técnico responsable. */
    ASIGNADA("Asignada"),
    /** El técnico trabaja en la falla. */
    EN_ATENCION("En atención"),
    /** La atención está detenida temporalmente (por ejemplo, en espera de una pieza). */
    EN_ESPERA("En espera"),
    /** Atendida y cerrada con la solución registrada. */
    CERRADA("Cerrada");

    private final String etiqueta;

    EstadoSolicitud(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    /**
     * Nombre legible del estado.
     *
     * @return etiqueta en español
     */
    public String etiqueta() {
        return etiqueta;
    }

    /**
     * Indica si la solicitud sigue abierta (no cerrada).
     *
     * @return {@code true} salvo para {@link #CERRADA}
     */
    public boolean estaAbierta() {
        return this != CERRADA;
    }
}
