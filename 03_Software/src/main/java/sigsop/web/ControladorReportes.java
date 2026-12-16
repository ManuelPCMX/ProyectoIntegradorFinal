package sigsop.web;

import static sigsop.web.Html.e;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Map;
import java.util.stream.Collectors;
import sigsop.config.Contenedor;
import sigsop.dominio.ErrorDeValidacion;
import sigsop.dominio.EstadoSolicitud;
import sigsop.dominio.Laboratorio;
import sigsop.dominio.TipoFalla;
import sigsop.dominio.Usuario;
import sigsop.servicios.FiltroReporte;
import sigsop.servicios.Reporte;

/** Reportes de atención para la coordinación (RF-08): filtros, totales, vencidas, CSV e impresión. */
public final class ControladorReportes {

    private final Contenedor c;
    private final Plantilla plantilla;

    /**
     * Crea el controlador.
     *
     * @param contenedor servicios
     * @param plantilla  plantilla
     */
    public ControladorReportes(Contenedor contenedor, Plantilla plantilla) {
        this.c = contenedor;
        this.plantilla = plantilla;
    }

    /**
     * GET /reportes.
     *
     * @param p petición
     * @return página
     */
    public Respuesta reporte(Peticion p) {
        FiltroReporte filtro;
        try {
            filtro = filtro(p);
        } catch (ErrorDeValidacion ex) {
            p.sesion().avisar("error", String.join(" ", ex.getErrores().values()));
            return Respuesta.redirigir("/reportes");
        }
        Reporte r = c.reportes().generar(p.usuario(), filtro);
        String consulta = p.consulta().entrySet().stream().filter(x -> !x.getValue().isBlank())
                .map(x -> java.net.URLEncoder.encode(x.getKey(), java.nio.charset.StandardCharsets.UTF_8) + "="
                        + java.net.URLEncoder.encode(x.getValue(), java.nio.charset.StandardCharsets.UTF_8))
                .collect(Collectors.joining("&"));
        StringBuilder h = new StringBuilder(formularioFiltros(p));
        h.append("<div class=\"indicadores\">").append(indicador(r.total(), "Solicitudes en el filtro"))
         .append(indicador(r.vencidas(), "Alta vencidas (RN-03)"));
        r.porEstado().forEach((estado, total) -> h.append(indicador(total, estado)));
        h.append("</div><div class=\"botones no-imprimir\"><a class=\"boton\" href=\"/reportes/exportar.csv")
         .append(consulta.isEmpty() ? "" : "?" + e(consulta)).append("\">Exportar CSV</a>")
         .append("<button type=\"button\" class=\"boton\" data-imprimir>Imprimir / Guardar como PDF</button></div>")
         .append("<div class=\"rejilla-3\">").append(totales("Por laboratorio", r.porLaboratorio()))
         .append(totales("Por tipo de falla", r.porTipo())).append(totales("Por técnico", r.porTecnico())).append("</div>")
         .append("<div class=\"desplazable\"><table class=\"tabla\"><thead><tr><th>Folio</th><th>Registro</th><th>Laboratorio</th>")
         .append("<th>Equipo</th><th>Falla</th><th>Prioridad</th><th>Estado</th><th>Técnico</th><th>Min. hábiles a asignar</th>")
         .append("<th>Vencida</th></tr></thead><tbody>");
        for (Reporte.Fila f : r.filas()) {
            h.append("<tr").append(f.vencida() ? " class=\"vencida\"" : "").append("><td><a href=\"/solicitudes/")
             .append(e(f.folio())).append("\">").append(e(f.folio())).append("</a></td><td>").append(Html.fecha(f.fechaRegistro()))
             .append("</td><td>").append(e(f.laboratorio())).append("</td><td>").append(e(f.equipo())).append("</td><td>")
             .append(e(f.tipoFalla())).append("</td><td>").append(ControladorSolicitudes.prioridad(f.prioridad())).append("</td><td>")
             .append(ControladorSolicitudes.estado(f.estado())).append("</td><td>").append(e(f.tecnico())).append("</td><td>")
             .append(f.minutosHastaAsignar()).append("</td><td>").append(f.vencida() ? "<strong>Sí</strong>" : "No").append("</td></tr>");
        }
        h.append("</tbody></table></div><p class=\"nota\">Generado el ").append(Html.fecha(r.generadoEn()))
         .append(". «Vencida»: prioridad Alta con más de ").append(e(c.configuracion().texto("reglas.minutosAsignacionAlta")))
         .append(" minutos hábiles entre el registro y la asignación (RN-03).</p>");
        return Respuesta.html(plantilla.pagina(p, "Reporte de atención", h.toString()));
    }

    /**
     * GET /reportes/exportar.csv.
     *
     * @param p petición
     * @return archivo CSV
     */
    public Respuesta exportar(Peticion p) {
        Reporte r = c.reportes().generar(p.usuario(), filtro(p));
        return Respuesta.descarga("reporte-sigsop-" + LocalDate.now() + ".csv", "text/csv; charset=utf-8",
                c.reportes().exportarCsv(r));
    }

    private FiltroReporte filtro(Peticion p) {
        LocalDate desde = fecha(p.consulta("desde"), "desde");
        LocalDate hasta = fecha(p.consulta("hasta"), "hasta");
        if (desde != null && hasta != null && hasta.isBefore(desde)) {
            throw ErrorDeValidacion.de("hasta", "La fecha final no puede ser anterior a la inicial.");
        }
        EstadoSolicitud estado = null;
        String e = p.consulta("estado");
        if (e != null && !e.isBlank()) {
            try {
                estado = EstadoSolicitud.valueOf(e);
            } catch (IllegalArgumentException ex) {
                throw ErrorDeValidacion.de("estado", "Estado no válido.");
            }
        }
        return new FiltroReporte(desde, hasta, id(p.consulta("laboratorio")), id(p.consulta("tipoFalla")), id(p.consulta("tecnico")), estado);
    }

    private static LocalDate fecha(String valor, String campo) {
        if (valor == null || valor.isBlank()) {
            return null;
        }
        try {
            return LocalDate.parse(valor.strip());
        } catch (DateTimeParseException ex) {
            throw ErrorDeValidacion.de(campo, "Fecha no válida (use AAAA-MM-DD).");
        }
    }

    private static Long id(String valor) {
        try {
            return valor == null || valor.isBlank() ? null : Long.valueOf(valor.strip());
        } catch (NumberFormatException ex) {
            return null;
        }
    }

    private String formularioFiltros(Peticion p) {
        StringBuilder f = new StringBuilder("<form method=\"get\" action=\"/reportes\" class=\"tarjeta filtros no-imprimir\">")
                .append("<div><label for=\"desde\">Desde</label><input type=\"date\" id=\"desde\" name=\"desde\" value=\"")
                .append(e(p.consulta("desde"))).append("\"></div>")
                .append("<div><label for=\"hasta\">Hasta</label><input type=\"date\" id=\"hasta\" name=\"hasta\" value=\"")
                .append(e(p.consulta("hasta"))).append("\"></div>")
                .append("<div><label for=\"laboratorio\">Laboratorio</label><select id=\"laboratorio\" name=\"laboratorio\">")
                .append(Html.opcion("", "Todos", p.consulta("laboratorio")));
        for (Laboratorio l : c.catalogos().laboratorios()) {
            f.append(Html.opcion(l.getId(), l.getNombre(), p.consulta("laboratorio")));
        }
        f.append("</select></div><div><label for=\"tipoFalla\">Tipo de falla</label><select id=\"tipoFalla\" name=\"tipoFalla\">")
         .append(Html.opcion("", "Todos", p.consulta("tipoFalla")));
        for (TipoFalla t : c.catalogos().tiposDeFalla()) {
            f.append(Html.opcion(t.getId(), t.getNombre(), p.consulta("tipoFalla")));
        }
        f.append("</select></div><div><label for=\"tecnico\">Técnico</label><select id=\"tecnico\" name=\"tecnico\">")
         .append(Html.opcion("", "Todos", p.consulta("tecnico")));
        for (Usuario t : c.usuarios().tecnicosActivos()) {
            f.append(Html.opcion(t.getId(), t.getNombreCompleto(), p.consulta("tecnico")));
        }
        f.append("</select></div><div><label for=\"estado\">Estado</label><select id=\"estado\" name=\"estado\">")
         .append(Html.opcion("", "Todos", p.consulta("estado")));
        for (EstadoSolicitud e : EstadoSolicitud.values()) {
            f.append(Html.opcion(e.name(), e.etiqueta(), p.consulta("estado")));
        }
        return f.append("</select></div><div class=\"botones\"><button type=\"submit\" class=\"boton primario\">Aplicar filtros</button>")
                .append("<a class=\"boton\" href=\"/reportes\">Limpiar</a></div></form>").toString();
    }

    private static String indicador(long valor, String texto) {
        return "<div class=\"indicador\"><span class=\"valor\">" + valor + "</span><span class=\"texto\">" + e(texto) + "</span></div>";
    }

    private static String totales(String titulo, Map<String, Long> totales) {
        StringBuilder t = new StringBuilder("<section class=\"tarjeta\"><h2>").append(e(titulo)).append("</h2>");
        if (totales.isEmpty()) {
            return t.append("<p class=\"vacio\">Sin datos.</p></section>").toString();
        }
        t.append("<ul class=\"totales\">");
        totales.forEach((k, v) -> t.append("<li><span>").append(e(k)).append("</span><strong>").append(v).append("</strong></li>"));
        return t.append("</ul></section>").toString();
    }
}
