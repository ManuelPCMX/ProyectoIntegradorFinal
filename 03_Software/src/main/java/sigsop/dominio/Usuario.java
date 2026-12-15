package sigsop.dominio;

import java.time.LocalDateTime;

/**
 * Cuenta de usuario del sistema. La contraseña nunca se guarda en claro: se
 * conserva un hash PBKDF2 autodescriptivo (algoritmo, iteraciones, sal y hash).
 */
public final class Usuario {

    private long id;
    private final String nombreUsuario;
    private String nombreCompleto;
    private String correo;
    private Rol rol;
    private String hashContrasena;
    private boolean activo;
    private int intentosFallidos;
    private LocalDateTime bloqueadoHasta;

    /**
     * Crea un usuario.
     *
     * @param id             identificador (0 si aún no se guarda)
     * @param nombreUsuario  nombre de inicio de sesión (único)
     * @param nombreCompleto nombre visible
     * @param correo         correo institucional
     * @param rol            rol del usuario
     * @param hashContrasena hash de la contraseña
     * @param activo         {@code false} si fue dado de baja
     */
    public Usuario(long id, String nombreUsuario, String nombreCompleto, String correo, Rol rol,
                   String hashContrasena, boolean activo) {
        this.id = id;
        this.nombreUsuario = nombreUsuario;
        this.nombreCompleto = nombreCompleto;
        this.correo = correo;
        this.rol = rol;
        this.hashContrasena = hashContrasena;
        this.activo = activo;
    }

    /** @return identificador */
    public long getId() { return id; }
    /** @param id identificador asignado por el repositorio */
    public void setId(long id) { this.id = id; }
    /** @return nombre de inicio de sesión */
    public String getNombreUsuario() { return nombreUsuario; }
    /** @return nombre visible */
    public String getNombreCompleto() { return nombreCompleto; }
    /** @param nombreCompleto nuevo nombre visible */
    public void setNombreCompleto(String nombreCompleto) { this.nombreCompleto = nombreCompleto; }
    /** @return correo institucional */
    public String getCorreo() { return correo; }
    /** @param correo nuevo correo */
    public void setCorreo(String correo) { this.correo = correo; }
    /** @return rol */
    public Rol getRol() { return rol; }
    /** @param rol nuevo rol */
    public void setRol(Rol rol) { this.rol = rol; }
    /** @return hash de la contraseña */
    public String getHashContrasena() { return hashContrasena; }
    /** @param hashContrasena nuevo hash */
    public void setHashContrasena(String hashContrasena) { this.hashContrasena = hashContrasena; }
    /** @return {@code true} si la cuenta está activa */
    public boolean isActivo() { return activo; }
    /** @param activo estado de la cuenta (baja lógica) */
    public void setActivo(boolean activo) { this.activo = activo; }
    /** @return intentos fallidos consecutivos de inicio de sesión */
    public int getIntentosFallidos() { return intentosFallidos; }
    /** @param intentosFallidos intentos fallidos consecutivos */
    public void setIntentosFallidos(int intentosFallidos) { this.intentosFallidos = intentosFallidos; }
    /** @return fecha y hora hasta la que la cuenta está bloqueada, o {@code null} */
    public LocalDateTime getBloqueadoHasta() { return bloqueadoHasta; }
    /** @param bloqueadoHasta fin del bloqueo temporal, o {@code null} */
    public void setBloqueadoHasta(LocalDateTime bloqueadoHasta) { this.bloqueadoHasta = bloqueadoHasta; }

    /**
     * Indica si la cuenta está bloqueada en el instante indicado.
     *
     * @param ahora instante de referencia
     * @return {@code true} si el bloqueo sigue vigente
     */
    public boolean estaBloqueado(LocalDateTime ahora) {
        return bloqueadoHasta != null && ahora.isBefore(bloqueadoHasta);
    }
}
