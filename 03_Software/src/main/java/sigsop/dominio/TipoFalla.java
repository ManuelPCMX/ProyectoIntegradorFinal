package sigsop.dominio;

/** Tipo de falla del catálogo, por ejemplo «No enciende» o «Sin red». */
public final class TipoFalla {

    private long id;
    private String nombre;
    private boolean activo;

    /**
     * Crea un tipo de falla.
     *
     * @param id     identificador (0 si aún no se guarda)
     * @param nombre nombre único
     * @param activo {@code false} si fue dado de baja
     */
    public TipoFalla(long id, String nombre, boolean activo) {
        this.id = id;
        this.nombre = nombre;
        this.activo = activo;
    }

    /** @return identificador */
    public long getId() { return id; }
    /** @param id identificador asignado */
    public void setId(long id) { this.id = id; }
    /** @return nombre */
    public String getNombre() { return nombre; }
    /** @param nombre nuevo nombre */
    public void setNombre(String nombre) { this.nombre = nombre; }
    /** @return {@code true} si está activo */
    public boolean isActivo() { return activo; }
    /** @param activo estado (baja lógica) */
    public void setActivo(boolean activo) { this.activo = activo; }
}
