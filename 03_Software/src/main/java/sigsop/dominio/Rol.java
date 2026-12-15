package sigsop.dominio;

/** Roles del sistema definidos en el SRS (sección 5). */
public enum Rol {
    /** Docente, estudiante o personal que registra fallas y consulta sus solicitudes. */
    SOLICITANTE("Solicitante"),
    /** Atiende las solicitudes asignadas, actualiza su estado y las cierra. */
    TECNICO("Técnico"),
    /** Asigna solicitudes y prioridades, cierra solicitudes y consulta reportes. */
    COORDINADOR("Coordinador"),
    /** Gestiona usuarios, roles y catálogos. */
    ADMINISTRADOR("Administrador");

    private final String etiqueta;

    Rol(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    /**
     * Nombre legible del rol.
     *
     * @return etiqueta en español
     */
    public String etiqueta() {
        return etiqueta;
    }
}
