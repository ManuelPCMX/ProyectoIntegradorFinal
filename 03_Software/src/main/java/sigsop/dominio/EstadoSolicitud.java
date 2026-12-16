package sigsop.dominio;

/**
 * Estados de una solicitud (SRS, figura 5). Es el valor que se guarda y se muestra;
 * las reglas de cada estado están en {@link EstadoDeSolicitud} (patrón State).
 */
public enum EstadoSolicitud {
    /** Recién registrada, pendiente de asignación. */
    REGISTRADA("Registrada", new EstadoDeSolicitud.Registrada()),
    /** Asignada a un técnico responsable. */
    ASIGNADA("Asignada", new EstadoDeSolicitud.Asignada()),
    /** El técnico trabaja en la falla. */
    EN_ATENCION("En atención", new EstadoDeSolicitud.EnAtencion()),
    /** La atención está detenida temporalmente (por ejemplo, en espera de una pieza). */
    EN_ESPERA("En espera", new EstadoDeSolicitud.EnEspera()),
    /** Atendida y cerrada con la solución registrada. */
    CERRADA("Cerrada", new EstadoDeSolicitud.Cerrada());

    private final String etiqueta;
    private final EstadoDeSolicitud comportamiento;

    EstadoSolicitud(String etiqueta, EstadoDeSolicitud comportamiento) {
        this.etiqueta = etiqueta;
        this.comportamiento = comportamiento;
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
     * Reglas del estado (patrón State).
     *
     * @return comportamiento compartido y sin datos propios
     */
    public EstadoDeSolicitud comportamiento() {
        return comportamiento;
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
