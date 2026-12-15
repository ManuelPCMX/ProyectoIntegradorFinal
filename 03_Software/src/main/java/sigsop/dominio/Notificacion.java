package sigsop.dominio;

import java.time.LocalDateTime;

/** Aviso dirigido a un usuario sobre un cambio en una solicitud (RF-05). */
public final class Notificacion {

    private long id;
    private final long usuarioId;
    private final String folio;
    private final LocalDateTime fecha;
    private final String asunto;
    private final String mensaje;
    private boolean leida;

    /**
     * Crea una notificación.
     *
     * @param id        identificador (0 si aún no se guarda)
     * @param usuarioId destinatario
     * @param folio     solicitud relacionada
     * @param fecha     fecha y hora
     * @param asunto    asunto breve
     * @param mensaje   texto del aviso
     * @param leida     {@code true} si el usuario ya la vio
     */
    public Notificacion(long id, long usuarioId, String folio, LocalDateTime fecha, String asunto, String mensaje,
                        boolean leida) {
        this.id = id;
        this.usuarioId = usuarioId;
        this.folio = folio;
        this.fecha = fecha;
        this.asunto = asunto;
        this.mensaje = mensaje;
        this.leida = leida;
    }

    /** @return identificador */
    public long getId() { return id; }
    /** @param id identificador asignado */
    public void setId(long id) { this.id = id; }
    /** @return destinatario */
    public long getUsuarioId() { return usuarioId; }
    /** @return folio relacionado */
    public String getFolio() { return folio; }
    /** @return fecha y hora */
    public LocalDateTime getFecha() { return fecha; }
    /** @return asunto */
    public String getAsunto() { return asunto; }
    /** @return mensaje */
    public String getMensaje() { return mensaje; }
    /** @return {@code true} si ya se leyó */
    public boolean isLeida() { return leida; }
    /** @param leida marca de lectura */
    public void setLeida(boolean leida) { this.leida = leida; }
}
