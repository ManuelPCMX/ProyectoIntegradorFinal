package sigsop.web;

import java.time.Instant;

/** Sesión de un navegador: usuario autenticado (o ninguno), token CSRF y mensaje flash. */
public final class Sesion {

    private final String id;
    private final String tokenCsrf;
    private final Long usuarioId;
    private volatile Instant ultimoAcceso;
    private volatile String mensaje;
    private volatile String tipoMensaje;

    Sesion(String id, String tokenCsrf, Long usuarioId, Instant ahora) {
        this.id = id;
        this.tokenCsrf = tokenCsrf;
        this.usuarioId = usuarioId;
        this.ultimoAcceso = ahora;
    }

    /** @return identificador secreto (valor de la cookie) */
    public String id() { return id; }
    /** @return token CSRF de los formularios de esta sesión */
    public String tokenCsrf() { return tokenCsrf; }
    /** @return usuario autenticado o {@code null} si es anónima */
    public Long usuarioId() { return usuarioId; }
    /** @return último acceso */
    Instant ultimoAcceso() { return ultimoAcceso; }

    void tocar(Instant ahora) {
        this.ultimoAcceso = ahora;
    }

    /**
     * Guarda un mensaje para la siguiente página (patrón Post/Redirect/Get).
     *
     * @param tipo  «exito» o «error»
     * @param texto mensaje
     */
    public void avisar(String tipo, String texto) {
        this.tipoMensaje = tipo;
        this.mensaje = texto;
    }

    /**
     * Obtiene y borra el mensaje pendiente.
     *
     * @return arreglo {tipo, texto} o {@code null}
     */
    public synchronized String[] consumirMensaje() {
        if (mensaje == null) {
            return null;
        }
        String[] m = {tipoMensaje, mensaje};
        mensaje = null;
        return m;
    }
}
