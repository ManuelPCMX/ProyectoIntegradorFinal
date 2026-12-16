package sigsop.web;

import static sigsop.web.Html.e;

import sigsop.config.Contenedor;
import sigsop.config.InformacionDeVersion;
import sigsop.dominio.Rol;
import sigsop.dominio.Usuario;

/** Estructura común de las páginas: encabezado, navegación por rol, mensajes y pie. */
public final class Plantilla {

    private final Contenedor contenedor;
    private final String version = InformacionDeVersion.version();

    /**
     * Crea la plantilla.
     *
     * @param contenedor servicios de la aplicación
     */
    public Plantilla(Contenedor contenedor) {
        this.contenedor = contenedor;
    }

    /**
     * Genera una página completa.
     *
     * @param p      petición (usuario, sesión y mensaje flash)
     * @param titulo título de la página
     * @param cuerpo contenido HTML ya escapado
     * @return documento HTML
     */
    public String pagina(Peticion p, String titulo, String cuerpo) {
        StringBuilder html = new StringBuilder(4096);
        html.append("<!DOCTYPE html>\n<html lang=\"es\">\n<head>\n<meta charset=\"utf-8\">\n")
            .append("<meta name=\"viewport\" content=\"width=device-width, initial-scale=1\">\n")
            .append("<title>").append(e(titulo)).append(" · SIGSOP-Lab</title>\n")
            .append("<link rel=\"stylesheet\" href=\"/recursos/estilos.css\">\n")
            .append("<script src=\"/recursos/app.js\" defer></script>\n</head>\n<body>\n")
            .append("<a class=\"saltar\" href=\"#contenido\">Saltar al contenido</a>\n")
            .append("<header class=\"barra\"><div class=\"barra-interior\">")
            .append("<a class=\"marca\" href=\"/\"><span class=\"logo\" aria-hidden=\"true\">⚙</span> SIGSOP-Lab</a>");
        Usuario u = p.usuario();
        if (u != null) {
            html.append("<nav aria-label=\"Principal\"><ul class=\"menu\">").append(enlaces(u)).append("</ul></nav>")
                .append("<div class=\"cuenta\"><span class=\"quien\">").append(e(u.getNombreCompleto()))
                .append(" · <span class=\"rol\">").append(e(u.getRol().etiqueta())).append("</span></span>")
                .append("<a href=\"/cuenta\">Mi cuenta</a>")
                .append("<form method=\"post\" action=\"/logout\" class=\"en-linea\">").append(Html.csrf(p))
                .append("<button type=\"submit\" class=\"boton-enlace\">Salir</button></form></div>");
        }
        html.append("</div></header>\n<main id=\"contenido\" class=\"contenido\">\n");
        String[] mensaje = p.sesion() == null ? null : p.sesion().consumirMensaje();
        if (mensaje != null) {
            html.append("<div class=\"aviso aviso-").append(e(mensaje[0])).append("\" role=\"status\">")
                .append(e(mensaje[1])).append("</div>\n");
        }
        html.append("<h1>").append(e(titulo)).append("</h1>\n").append(cuerpo)
            .append("\n</main>\n<footer class=\"pie\">SIGSOP-Lab v").append(e(version))
            .append(" · Sistema de Gestión de Solicitudes de Soporte Técnico de Laboratorios de Informática</footer>\n")
            .append("</body>\n</html>\n");
        return html.toString();
    }

    private String enlaces(Usuario u) {
        StringBuilder m = new StringBuilder();
        m.append(enlace("/", "Inicio"));
        switch (u.getRol()) {
            case COORDINADOR -> m.append(enlace("/solicitudes", "Bandeja")).append(enlace("/solicitudes/nueva", "Nueva solicitud"))
                    .append(enlace("/reportes", "Reportes"));
            case TECNICO -> m.append(enlace("/solicitudes", "Mis asignaciones")).append(enlace("/solicitudes/nueva", "Nueva solicitud"));
            case ADMINISTRADOR -> m.append(enlace("/admin/usuarios", "Usuarios")).append(enlace("/admin/catalogos", "Catálogos"))
                    .append(enlace("/solicitudes", "Mis solicitudes"));
            default -> m.append(enlace("/solicitudes/nueva", "Nueva solicitud")).append(enlace("/solicitudes", "Mis solicitudes"));
        }
        long noLeidas = contenedor.repositorios().notificaciones().deUsuario(u.getId()).stream()
                .filter(n -> !n.isLeida()).count();
        m.append("<li><a href=\"/notificaciones\">Notificaciones")
         .append(noLeidas > 0 ? " <span class=\"contador\" aria-label=\"" + noLeidas + " sin leer\">" + noLeidas + "</span>" : "")
         .append("</a></li>");
        return m.toString();
    }

    private static String enlace(String ruta, String texto) {
        return "<li><a href=\"" + ruta + "\">" + e(texto) + "</a></li>";
    }

    /**
     * Indica si el rol puede registrar solicitudes (todos los roles autenticados, RF-01).
     *
     * @param rol rol
     * @return siempre {@code true}; se conserva para documentar la regla
     */
    static boolean puedeRegistrar(Rol rol) {
        return rol != null;
    }
}
