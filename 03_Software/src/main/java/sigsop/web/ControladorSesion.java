package sigsop.web;

import static sigsop.web.Html.e;

import java.util.Map;
import sigsop.config.Contenedor;
import sigsop.dominio.ErrorDeValidacion;
import sigsop.dominio.OperacionNoPermitida;
import sigsop.dominio.Usuario;

/** Inicio y cierre de sesión, y cambio de contraseña (RF-10, RNF-03). */
public final class ControladorSesion {

    private final Contenedor contenedor;
    private final Plantilla plantilla;
    private final GestorDeSesiones sesiones;
    private final boolean cookieSegura;

    /**
     * Crea el controlador.
     *
     * @param contenedor servicios
     * @param plantilla  plantilla de páginas
     * @param sesiones   gestor de sesiones
     */
    public ControladorSesion(Contenedor contenedor, Plantilla plantilla, GestorDeSesiones sesiones) {
        this.contenedor = contenedor;
        this.plantilla = plantilla;
        this.sesiones = sesiones;
        this.cookieSegura = contenedor.configuracion().booleano("seguridad.cookieSegura");
    }

    /**
     * GET /login: muestra el formulario (crea una sesión anónima para el token CSRF).
     *
     * @param p petición
     * @return página
     */
    public Respuesta formulario(Peticion p) {
        if (p.usuario() != null) {
            return Respuesta.redirigir("/");
        }
        asegurarSesionAnonima(p);
        return Respuesta.html(paginaLogin(p, "", null, 200).body);
    }

    /**
     * POST /login: autentica y emite una sesión nueva.
     *
     * @param p petición
     * @return redirección o formulario con error
     */
    public Respuesta entrar(Peticion p) {
        String usuario = p.campo("usuario");
        try {
            Usuario u = contenedor.autenticacion().autenticar(usuario, p.campo("contrasena"));
            Sesion nueva = sesiones.autenticar(p.sesion(), u.getId());
            p.agregarCookie(ServidorWeb.cookieDeSesion(nueva, cookieSegura));
            nueva.avisar("exito", "Bienvenido(a), " + u.getNombreCompleto() + ".");
            String destino = p.campo("destino");
            boolean destinoLocal = Respuesta.esRutaLocal(destino) && !destino.startsWith("/login");
            return Respuesta.redirigir(destinoLocal ? destino : "/");
        } catch (OperacionNoPermitida ex) {
            Pagina pagina = paginaLogin(p, usuario, ex.getMessage(), 401);
            return Respuesta.html(pagina.estado, pagina.body);
        }
    }

    /**
     * POST /logout: cierra la sesión.
     *
     * @param p petición
     * @return redirección al inicio de sesión
     */
    public Respuesta salir(Peticion p) {
        sesiones.cerrar(p.sesion());
        p.agregarCookie(ServidorWeb.cookieDeSesion(null, cookieSegura));
        return Respuesta.redirigir("/login");
    }

    /**
     * GET /cuenta: datos de la cuenta y cambio de contraseña.
     *
     * @param p petición
     * @return página
     */
    public Respuesta cuenta(Peticion p) {
        return Respuesta.html(paginaCuenta(p, Map.of()));
    }

    /**
     * POST /cuenta/contrasena: cambia la contraseña propia y cierra las demás sesiones del usuario.
     *
     * @param p petición
     * @return redirección o formulario con errores
     */
    public Respuesta cambiarContrasena(Peticion p) {
        try {
            contenedor.autenticacion().cambiarContrasena(p.usuario(), p.campo("actual"), p.campo("nueva"), p.campo("confirmacion"));
            sesiones.cerrarDeUsuario(p.usuario().getId(), p.sesion());
            p.sesion().avisar("exito", "La contraseña se actualizó.");
            return Respuesta.redirigir("/cuenta");
        } catch (ErrorDeValidacion ex) {
            return Respuesta.html(422, paginaCuenta(p, ex.getErrores()));
        }
    }

    private void asegurarSesionAnonima(Peticion p) {
        if (p.sesion() == null) {
            Sesion anonima = sesiones.crearAnonima();
            p.sesion(anonima);
            p.agregarCookie(ServidorWeb.cookieDeSesion(anonima, cookieSegura));
        }
    }

    private record Pagina(int estado, String body) { }

    private Pagina paginaLogin(Peticion p, String usuario, String error, int estado) {
        asegurarSesionAnonima(p);
        String destino = p.consulta("destino") != null ? p.consulta("destino") : p.campo("destino");
        String cuerpo = "<div class=\"tarjeta acceso\">"
                + "<p class=\"subtitulo\">Sistema de Gestión de Solicitudes de Soporte Técnico de Laboratorios de Informática</p>"
                + (error == null ? "" : "<div class=\"aviso aviso-error\" role=\"alert\">" + e(error) + "</div>")
                + "<form method=\"post\" action=\"/login\" class=\"formulario\">" + Html.csrf(p)
                + "<input type=\"hidden\" name=\"destino\" value=\"" + e(destino) + "\">"
                + "<label for=\"usuario\">Usuario</label>"
                + "<input id=\"usuario\" name=\"usuario\" autocomplete=\"username\" required maxlength=\"30\" value=\"" + e(usuario) + "\">"
                + "<label for=\"contrasena\">Contraseña</label>"
                + "<input id=\"contrasena\" name=\"contrasena\" type=\"password\" autocomplete=\"current-password\" required maxlength=\"64\">"
                + "<button type=\"submit\" class=\"boton primario\">Iniciar sesión</button></form>"
                + "<p class=\"nota\">¿Olvidó su contraseña? Solicite al administrador que la restablezca.</p></div>";
        return new Pagina(estado, plantilla.pagina(p, "Iniciar sesión", cuerpo));
    }

    private String paginaCuenta(Peticion p, Map<String, String> errores) {
        Usuario u = p.usuario();
        String cuerpo = "<div class=\"rejilla-2\"><section class=\"tarjeta\"><h2>Mis datos</h2><dl class=\"datos\">"
                + "<dt>Usuario</dt><dd>" + e(u.getNombreUsuario()) + "</dd>"
                + "<dt>Nombre</dt><dd>" + e(u.getNombreCompleto()) + "</dd>"
                + "<dt>Correo</dt><dd>" + e(u.getCorreo()) + "</dd>"
                + "<dt>Rol</dt><dd>" + e(u.getRol().etiqueta()) + "</dd></dl></section>"
                + "<section class=\"tarjeta\"><h2>Cambiar contraseña</h2>"
                + "<form method=\"post\" action=\"/cuenta/contrasena\" class=\"formulario\">" + Html.csrf(p)
                + "<label for=\"actual\">Contraseña actual</label>"
                + "<input id=\"actual\" name=\"actual\" type=\"password\" autocomplete=\"current-password\" required"
                + Html.invalido(errores, "actual") + ">" + Html.error(errores, "actual")
                + "<label for=\"nueva\">Contraseña nueva</label>"
                + "<input id=\"nueva\" name=\"nueva\" type=\"password\" autocomplete=\"new-password\" required minlength=\"8\" maxlength=\"64\""
                + Html.invalido(errores, "nueva") + ">" + Html.error(errores, "nueva")
                + "<p class=\"ayuda\">De 8 a 64 caracteres, con letras y números.</p>"
                + "<label for=\"confirmacion\">Confirmar contraseña nueva</label>"
                + "<input id=\"confirmacion\" name=\"confirmacion\" type=\"password\" autocomplete=\"new-password\" required"
                + Html.invalido(errores, "confirmacion") + ">" + Html.error(errores, "confirmacion")
                + "<button type=\"submit\" class=\"boton primario\">Guardar contraseña</button></form></section></div>";
        return plantilla.pagina(p, "Mi cuenta", cuerpo);
    }
}
