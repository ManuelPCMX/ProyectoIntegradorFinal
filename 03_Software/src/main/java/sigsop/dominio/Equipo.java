package sigsop.dominio;

/** Equipo de cómputo de un laboratorio (catálogo administrado en RF-09). */
public final class Equipo {

    private long id;
    private final long laboratorioId;
    private String codigo;
    private String descripcion;
    private boolean activo;

    /**
     * Crea un equipo.
     *
     * @param id            identificador (0 si aún no se guarda)
     * @param laboratorioId laboratorio al que pertenece
     * @param codigo        código visible, por ejemplo «L2-PC12»
     * @param descripcion   descripción breve
     * @param activo        {@code false} si fue dado de baja
     */
    public Equipo(long id, long laboratorioId, String codigo, String descripcion, boolean activo) {
        this.id = id;
        this.laboratorioId = laboratorioId;
        this.codigo = codigo;
        this.descripcion = descripcion;
        this.activo = activo;
    }

    /** @return identificador */
    public long getId() { return id; }
    /** @param id identificador asignado */
    public void setId(long id) { this.id = id; }
    /** @return laboratorio al que pertenece */
    public long getLaboratorioId() { return laboratorioId; }
    /** @return código visible */
    public String getCodigo() { return codigo; }
    /** @param codigo nuevo código */
    public void setCodigo(String codigo) { this.codigo = codigo; }
    /** @return descripción */
    public String getDescripcion() { return descripcion; }
    /** @param descripcion nueva descripción */
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }
    /** @return {@code true} si está activo */
    public boolean isActivo() { return activo; }
    /** @param activo estado (baja lógica) */
    public void setActivo(boolean activo) { this.activo = activo; }
}
