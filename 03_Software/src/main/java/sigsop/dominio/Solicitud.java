package sigsop.dominio;

import java.time.LocalDateTime;

/**
 * Solicitud de soporte técnico. Es la entidad central de SIGSOP-Lab: conserva los
 * datos mínimos (RN-01), la prioridad, el estado, el técnico responsable y las
 * fechas de registro, asignación y cierre.
 */
public final class Solicitud {

    private final String folio;
    private final long solicitanteId;
    private final long laboratorioId;
    private final Long equipoId;
    private final long tipoFallaId;
    private final String descripcion;
    private final boolean afectaServicio;
    private final LocalDateTime fechaRegistro;
    private Prioridad prioridad;
    private EstadoSolicitud estado;
    private Long tecnicoId;
    private LocalDateTime fechaAsignacion;
    private LocalDateTime fechaCierre;
    private String solucion;
    private Long cerradaPorId;

    /**
     * Crea una solicitud.
     *
     * @param folio          folio único {@code SOL-AAAA-NNNN}
     * @param solicitanteId  usuario que la registra
     * @param laboratorioId  laboratorio afectado
     * @param equipoId       equipo afectado, o {@code null} si es «sin equipo específico»
     * @param tipoFallaId    tipo de falla
     * @param descripcion    descripción de la falla
     * @param afectaServicio indicador de impacto (afecta una clase o deja el laboratorio sin servicio)
     * @param fechaRegistro  fecha y hora de registro
     */
    public Solicitud(String folio, long solicitanteId, long laboratorioId, Long equipoId, long tipoFallaId,
                     String descripcion, boolean afectaServicio, LocalDateTime fechaRegistro) {
        this.folio = folio;
        this.solicitanteId = solicitanteId;
        this.laboratorioId = laboratorioId;
        this.equipoId = equipoId;
        this.tipoFallaId = tipoFallaId;
        this.descripcion = descripcion;
        this.afectaServicio = afectaServicio;
        this.fechaRegistro = fechaRegistro;
        this.estado = EstadoSolicitud.REGISTRADA;
        this.prioridad = afectaServicio ? Prioridad.ALTA : null;
    }

    /** @return folio único */
    public String getFolio() { return folio; }
    /** @return usuario que registró la solicitud */
    public long getSolicitanteId() { return solicitanteId; }
    /** @return laboratorio afectado */
    public long getLaboratorioId() { return laboratorioId; }
    /** @return equipo afectado o {@code null} («sin equipo específico») */
    public Long getEquipoId() { return equipoId; }
    /** @return tipo de falla */
    public long getTipoFallaId() { return tipoFallaId; }
    /** @return descripción de la falla */
    public String getDescripcion() { return descripcion; }
    /** @return indicador de impacto */
    public boolean isAfectaServicio() { return afectaServicio; }
    /** @return fecha y hora de registro */
    public LocalDateTime getFechaRegistro() { return fechaRegistro; }
    /** @return prioridad, o {@code null} si aún no se define */
    public Prioridad getPrioridad() { return prioridad; }
    /** @param prioridad prioridad definida al asignar */
    void setPrioridad(Prioridad prioridad) { this.prioridad = prioridad; }
    /** @return estado actual */
    public EstadoSolicitud getEstado() { return estado; }
    /** @param estado nuevo estado */
    void setEstado(EstadoSolicitud estado) { this.estado = estado; }
    /** @return técnico responsable o {@code null} */
    public Long getTecnicoId() { return tecnicoId; }
    /** @param tecnicoId técnico responsable */
    void setTecnicoId(Long tecnicoId) { this.tecnicoId = tecnicoId; }
    /** @return fecha y hora de la primera asignación o {@code null} */
    public LocalDateTime getFechaAsignacion() { return fechaAsignacion; }
    /** @param fechaAsignacion fecha y hora de la primera asignación */
    void setFechaAsignacion(LocalDateTime fechaAsignacion) { this.fechaAsignacion = fechaAsignacion; }
    /** @return fecha y hora de cierre o {@code null} */
    public LocalDateTime getFechaCierre() { return fechaCierre; }
    /** @param fechaCierre fecha y hora de cierre */
    void setFechaCierre(LocalDateTime fechaCierre) { this.fechaCierre = fechaCierre; }
    /** @return solución registrada al cerrar o {@code null} */
    public String getSolucion() { return solucion; }
    /** @param solucion solución aplicada */
    void setSolucion(String solucion) { this.solucion = solucion; }
    /** @return usuario que cerró la solicitud o {@code null} */
    public Long getCerradaPorId() { return cerradaPorId; }
    /** @param cerradaPorId usuario que cerró la solicitud */
    void setCerradaPorId(Long cerradaPorId) { this.cerradaPorId = cerradaPorId; }

    /**
     * Asigna o reasigna la solicitud según las reglas de su estado.
     *
     * @param tecnico  técnico responsable
     * @param nueva    prioridad ya validada (RN-03)
     * @param momento  fecha y hora
     * @return {@link TipoEvento#ASIGNACION} o {@link TipoEvento#REASIGNACION}
     * @throws OperacionNoPermitida si el estado no lo admite
     */
    public TipoEvento asignar(long tecnico, Prioridad nueva, LocalDateTime momento) {
        return estado.comportamiento().asignar(this, tecnico, nueva, momento);
    }

    /**
     * Cambia el estado por decisión del técnico (RF-04).
     *
     * @param destino estado destino
     * @throws OperacionNoPermitida si la transición no existe
     */
    public void cambiarEstado(EstadoSolicitud destino) {
        estado.comportamiento().cambiarA(this, destino);
    }

    /**
     * Comprueba que la solicitud admite comentarios.
     *
     * @throws OperacionNoPermitida si está cerrada
     */
    public void exigirComentable() {
        estado.comportamiento().exigirComentable();
    }

    /**
     * Cierra la solicitud con su solución (RN-04).
     *
     * @param aplicada solución aplicada
     * @param autor    usuario que cierra
     * @param momento  fecha y hora
     * @throws OperacionNoPermitida si el estado no lo admite
     */
    public void cerrar(String aplicada, long autor, LocalDateTime momento) {
        estado.comportamiento().cerrar(this, aplicada, autor, momento);
    }

    /**
     * Restaura los datos de seguimiento leídos de la persistencia, sin aplicar las
     * reglas de transición. Es la única forma de fijar el estado desde otro paquete.
     *
     * @param guardado   estado guardado
     * @param nivel      prioridad o {@code null}
     * @param tecnico    técnico o {@code null}
     * @param asignacion fecha de asignación o {@code null}
     * @param cierre     fecha de cierre o {@code null}
     * @param aplicada   solución o {@code null}
     * @param autor      usuario que cerró o {@code null}
     */
    public void restaurar(EstadoSolicitud guardado, Prioridad nivel, Long tecnico, LocalDateTime asignacion,
                          LocalDateTime cierre, String aplicada, Long autor) {
        this.estado = guardado;
        this.prioridad = nivel;
        this.tecnicoId = tecnico;
        this.fechaAsignacion = asignacion;
        this.fechaCierre = cierre;
        this.solucion = aplicada;
        this.cerradaPorId = autor;
    }

    /**
     * Indica si la solicitud describe la misma falla que otra: mismo laboratorio,
     * mismo equipo (o ambos «sin equipo específico») y mismo tipo de falla (RF-02).
     *
     * @param laboratorio laboratorio
     * @param equipo      equipo o {@code null}
     * @param tipoFalla   tipo de falla
     * @return {@code true} si coinciden los tres datos
     */
    public boolean esMismaFalla(long laboratorio, Long equipo, long tipoFalla) {
        boolean mismoEquipo = equipoId == null ? equipo == null : equipoId.equals(equipo);
        return laboratorioId == laboratorio && mismoEquipo && tipoFallaId == tipoFalla;
    }
}
