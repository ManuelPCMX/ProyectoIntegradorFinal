package sigsop.dominio;

/** Laboratorio de informática (catálogo administrado en RF-09). */
public final class Laboratorio {

    private long id;
    private String nombre;
    private String ubicacion;
    private boolean activo;

    /**
     * Crea un laboratorio.
     *
     * @param id        identificador (0 si aún no se guarda)
     * @param nombre    nombre único, por ejemplo «Laboratorio 2»
     * @param ubicacion edificio y piso
     * @param activo    {@code false} si fue dado de baja
     */
    public Laboratorio(long id, String nombre, String ubicacion, boolean activo) {
        this.id = id;
        this.nombre = nombre;
        this.ubicacion = ubicacion;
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
    /** @return ubicación */
    public String getUbicacion() { return ubicacion; }
    /** @param ubicacion nueva ubicación */
    public void setUbicacion(String ubicacion) { this.ubicacion = ubicacion; }
    /** @return {@code true} si está activo */
    public boolean isActivo() { return activo; }
    /** @param activo estado (baja lógica) */
    public void setActivo(boolean activo) { this.activo = activo; }
}
