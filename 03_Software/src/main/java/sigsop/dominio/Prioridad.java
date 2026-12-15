package sigsop.dominio;

/** Prioridad de atención de una solicitud (RF-03, RN-03). */
public enum Prioridad {
    /** Afecta una clase en curso o deja el laboratorio sin servicio. */
    ALTA("Alta"),
    /** Prioridad intermedia definida por el coordinador. */
    MEDIA("Media"),
    /** Prioridad baja definida por el coordinador. */
    BAJA("Baja");

    private final String etiqueta;

    Prioridad(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    /**
     * Nombre legible de la prioridad.
     *
     * @return etiqueta en español
     */
    public String etiqueta() {
        return etiqueta;
    }
}
