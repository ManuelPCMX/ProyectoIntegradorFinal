package sigsop.web;

import static sigsop.web.Html.e;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;
import sigsop.config.Contenedor;
import sigsop.config.InformacionDeVersion;
import sigsop.dominio.EstadoSolicitud;
import sigsop.dominio.NoEncontrado;
import sigsop.dominio.Notificacion;
import sigsop.dominio.Prioridad;
import sigsop.dominio.Solicitud;
import sigsop.dominio.Usuario;
import sigsop.persistencia.ErrorDePersistencia;

/** Página de inicio por rol, notificaciones, punto de salud y recursos estáticos. */
public final class ControladorPanel {

    private static final Logger REGISTRO = Logger.getLogger(ControladorPanel.class.getName());
    private static final Map<String, String> TIPOS = Map.of("css", "text/css; charset=utf-8",
            "js", "text/javascript; charset=utf-8", "svg", "image/svg+xml", "ico", "image/x-icon");

    private final Contenedor c;
    private final Plantilla plantilla;
    private final ControladorSolicitudes solicitudes;
    private final Clock reloj;
    private final LocalDateTime inicio;

    /**
     * Crea el controlador.
     *
     * @param contenedor  servicios
     * @param plantilla   plantilla
     * @param solicitudes controlador de solicitudes (reutiliza su tabla)
     * @param reloj       reloj
     */
    public ControladorPanel(Contenedor contenedor, Plantilla plantilla, ControladorSolicitudes solicitudes, Clock reloj) {
        this.c = contenedor;
        this.plantilla = plantilla;
        this.solicitudes = solicitudes;
        this.reloj = reloj;
        this.inicio = LocalDateTime.now(reloj);
    }

    /**
     * GET /: resumen según el rol.
     *
     * @param p petición
     * @return página
     */
    public Respuesta inicio(Peticion p) {
        Usuario u = p.usuario();
        List<Solicitud> visibles = c.solicitudes().listarVisibles(u);
        StringBuilder h = new StringBuilder();
        switch (u.getRol()) {
            case COORDINADOR -> {
                List<Solicitud> porAsignar = visibles.stream().filter(s -> s.getEstado() == EstadoSolicitud.REGISTRADA)
                        .sorted(Comparator.comparing(Solicitud::getFechaRegistro)).toList();
                LocalDateTime ahora = LocalDateTime.now(reloj);
                long vencidas = visibles.stream().filter(s -> s.getEstado().estaAbierta())
                        .filter(s -> c.reportes().estaVencida(s, ahora)).count();
                h.append("<div class=\"indicadores\">")
                 .append(indicador(porAsignar.size(), "Por asignar", "/solicitudes?estado=REGISTRADA"))
                 .append(indicador(visibles.stream().filter(s -> s.getEstado().estaAbierta() && s.getPrioridad() == Prioridad.ALTA).count(),
                         "Abiertas de prioridad Alta", "/solicitudes"))
                 .append(indicador(vencidas, "Alta vencidas (RN-03)", "/reportes"))
                 .append(indicador(visibles.stream().filter(s -> s.getEstado().estaAbierta()).count(), "Abiertas en total", "/solicitudes"))
                 .append("</div><h2>Pendientes de asignar (más antiguas primero)</h2>")
                 .append(solicitudes.tabla(porAsignar, "No hay solicitudes pendientes de asignar."));
            }
            case TECNICO -> {
                List<Solicitud> mias = visibles.stream().filter(s -> s.getTecnicoId() != null && s.getTecnicoId() == u.getId())
                        .filter(s -> s.getEstado().estaAbierta()).toList();
                h.append("<div class=\"indicadores\">")
                 .append(indicador(mias.stream().filter(s -> s.getEstado() == EstadoSolicitud.ASIGNADA).count(), "Por iniciar", "/solicitudes?estado=ASIGNADA"))
                 .append(indicador(mias.stream().filter(s -> s.getEstado() == EstadoSolicitud.EN_ATENCION).count(), "En atención", "/solicitudes?estado=EN_ATENCION"))
                 .append(indicador(mias.stream().filter(s -> s.getEstado() == EstadoSolicitud.EN_ESPERA).count(), "En espera", "/solicitudes?estado=EN_ESPERA"))
                 .append("</div><h2>Mis solicitudes abiertas</h2>").append(solicitudes.tabla(mias, "No tiene solicitudes abiertas asignadas."));
            }
            case ADMINISTRADOR -> h.append("<div class=\"indicadores\">")
                 .append(indicador(c.repositorios().usuarios().listar().stream().filter(Usuario::isActivo).count(), "Usuarios activos", "/admin/usuarios"))
                 .append(indicador(c.catalogos().laboratoriosActivos().size(), "Laboratorios", "/admin/catalogos"))
                 .append(indicador(c.catalogos().equiposActivos().size(), "Equipos", "/admin/catalogos"))
                 .append(indicador(c.catalogos().tiposActivos().size(), "Tipos de falla", "/admin/catalogos"))
                 .append("</div>");
            default -> {
                h.append("<div class=\"tarjeta destacada\"><p>¿Hay una falla en un laboratorio? Regístrela y dé seguimiento con su folio.</p>")
                 .append("<a class=\"boton primario\" href=\"/solicitudes/nueva\">Registrar una falla</a></div>")
                 .append("<h2>Mis solicitudes recientes</h2>")
                 .append(solicitudes.tabla(visibles.stream().limit(5).toList(), "Aún no ha registrado solicitudes."));
            }
        }
        return Respuesta.html(plantilla.pagina(p, "Hola, " + u.getNombreCompleto(), h.toString()));
    }

    private static String indicador(long valor, String texto, String enlace) {
        return "<a class=\"indicador\" href=\"" + enlace + "\"><span class=\"valor\">" + valor + "</span><span class=\"texto\">"
                + e(texto) + "</span></a>";
    }

    /**
     * GET /notificaciones.
     *
     * @param p petición
     * @return página
     */
    public Respuesta notificaciones(Peticion p) {
        List<Notificacion> lista = c.repositorios().notificaciones().deUsuario(p.usuario().getId());
        StringBuilder h = new StringBuilder();
        if (lista.stream().anyMatch(n -> !n.isLeida())) {
            h.append("<form method=\"post\" action=\"/notificaciones/leidas\">").append(Html.csrf(p))
             .append("<button type=\"submit\" class=\"boton\">Marcar todas como leídas</button></form>");
        }
        if (lista.isEmpty()) {
            h.append("<p class=\"vacio\">No tiene notificaciones.</p>");
        }
        h.append("<ul class=\"notificaciones\">");
        for (Notificacion n : lista) {
            h.append("<li class=\"tarjeta").append(n.isLeida() ? "" : " no-leida").append("\"><p class=\"meta\">")
             .append(Html.fecha(n.getFecha())).append(n.isLeida() ? "" : " · <strong>Nueva</strong>").append("</p><h2>")
             .append("<a href=\"/solicitudes/").append(e(n.getFolio())).append("\">").append(e(n.getAsunto())).append("</a></h2><p>")
             .append(e(n.getMensaje())).append("</p></li>");
        }
        h.append("</ul><p class=\"nota\">Los avisos por correo se depositan en el buzón de salida del servidor (cambio CC-02).</p>");
        return Respuesta.html(plantilla.pagina(p, "Notificaciones", h.toString()));
    }

    /**
     * POST /notificaciones/leidas.
     *
     * @param p petición
     * @return redirección
     */
    public Respuesta marcarLeidas(Peticion p) {
        for (Notificacion n : c.repositorios().notificaciones().deUsuario(p.usuario().getId())) {
            if (!n.isLeida()) {
                n.setLeida(true);
                c.repositorios().notificaciones().guardar(n);
            }
        }
        return Respuesta.redirigir("/notificaciones");
    }

    /**
     * GET /salud: estado del servicio para el monitoreo y el pipeline (JSON).
     *
     * @param p petición
     * @return 200 si la base de datos responde y su directorio es escribible, 503 si no
     */
    public Respuesta salud(Peticion p) {
        boolean datosOk = "memoria".equalsIgnoreCase(c.configuracion().texto("persistencia.tipo"))
                || Files.isWritable(c.configuracion().directorioDeDatos()) && baseDeDatosResponde();
        String json = "{\"estado\":\"" + (datosOk ? "OK" : "DEGRADADO") + "\",\"version\":\"" + InformacionDeVersion.version()
                + "\",\"inicio\":\"" + inicio + "\",\"ahora\":\"" + LocalDateTime.now(reloj) + "\"}";
        return Respuesta.contenido(datosOk ? 200 : 503, "application/json; charset=utf-8", ServidorWeb.utf8(json));
    }

    private boolean baseDeDatosResponde() {
        try {
            c.repositorios().usuarios().buscarPorId(0);
            return true;
        } catch (ErrorDePersistencia e) {
            REGISTRO.log(Level.SEVERE, "La base de datos no responde", e);
            return false;
        }
    }

    /**
     * GET /recursos/{archivo}: hojas de estilo y scripts empaquetados en el JAR.
     *
     * @param p petición
     * @return recurso
     * @throws IOException si no se puede leer
     */
    public Respuesta recurso(Peticion p) throws IOException {
        String archivo = p.parametro("archivo");
        if (archivo == null || !archivo.matches("[a-z0-9-]+\\.(css|js|svg|ico)")) {
            throw new NoEncontrado("Recurso inexistente.");
        }
        try (InputStream entrada = ControladorPanel.class.getResourceAsStream("/web/" + archivo)) {
            if (entrada == null) {
                throw new NoEncontrado("Recurso inexistente.");
            }
            String extension = archivo.substring(archivo.lastIndexOf('.') + 1);
            return Respuesta.contenido(200, TIPOS.get(extension), entrada.readAllBytes())
                    .conCabecera("Cache-Control", "public, max-age=3600");
        }
    }
}
