package sigsop.web;

import static sigsop.web.Html.e;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import sigsop.config.Contenedor;
import sigsop.dominio.Equipo;
import sigsop.dominio.ErrorDeValidacion;
import sigsop.dominio.EstadoSolicitud;
import sigsop.dominio.EventoHistorial;
import sigsop.dominio.Laboratorio;
import sigsop.dominio.NoEncontrado;
import sigsop.dominio.OperacionNoPermitida;
import sigsop.dominio.Prioridad;
import sigsop.dominio.Rol;
import sigsop.dominio.Solicitud;
import sigsop.dominio.TipoFalla;
import sigsop.dominio.Usuario;
import sigsop.dominio.Vinculacion;
import sigsop.servicios.DatosNuevaSolicitud;
import sigsop.servicios.ResultadoRegistro;

/** Páginas del ciclo de vida de una solicitud: registrar, listar, consultar, asignar, atender y cerrar. */
public final class ControladorSolicitudes {

    private final Contenedor c;
    private final Plantilla plantilla;

    /**
     * Crea el controlador.
     *
     * @param contenedor servicios
     * @param plantilla  plantilla de páginas
     */
    public ControladorSolicitudes(Contenedor contenedor, Plantilla plantilla) {
        this.c = contenedor;
        this.plantilla = plantilla;
    }

    // ------------------------------------------------------------------ listado (RF-04, RF-06)

    /**
     * GET /solicitudes: bandeja según el rol (coordinador: todas con filtro de estado).
     *
     * @param p petición
     * @return página
     */
    public Respuesta lista(Peticion p) {
        Usuario u = p.usuario();
        List<Solicitud> visibles = c.solicitudes().listarVisibles(u);
        String estado = p.consulta("estado");
        if (estado != null && !estado.isBlank()) {
            visibles = visibles.stream().filter(s -> s.getEstado().name().equals(estado)).toList();
        }
        String titulo = switch (u.getRol()) {
            case COORDINADOR -> "Bandeja de solicitudes";
            case TECNICO -> "Mis asignaciones";
            default -> "Mis solicitudes";
        };
        StringBuilder cuerpo = new StringBuilder();
        cuerpo.append("<div class=\"acciones-superiores\"><a class=\"boton primario\" href=\"/solicitudes/nueva\">+ Nueva solicitud</a>");
        cuerpo.append("<form method=\"get\" action=\"/solicitudes\" class=\"filtro-estado\"><label for=\"estado\">Estado</label>")
              .append("<select id=\"estado\" name=\"estado\" data-autoenviar>").append(Html.opcion("", "Todos", estado));
        for (EstadoSolicitud e : EstadoSolicitud.values()) {
            cuerpo.append(Html.opcion(e.name(), e.etiqueta(), estado));
        }
        cuerpo.append("</select><noscript><button class=\"boton\">Filtrar</button></noscript></form></div>");
        if (u.getRol() == Rol.TECNICO) {
            cuerpo.append("<p class=\"nota\">Se muestran las solicitudes que tiene asignadas y las que usted registró.</p>");
        }
        cuerpo.append(tabla(visibles, "No hay solicitudes para mostrar."));
        return Respuesta.html(plantilla.pagina(p, titulo, cuerpo.toString()));
    }

    /**
     * Tabla responsiva de solicitudes (en pantallas angostas cada fila se muestra como tarjeta).
     *
     * @param solicitudes filas
     * @param vacio       mensaje si no hay filas
     * @return HTML
     */
    String tabla(List<Solicitud> solicitudes, String vacio) {
        if (solicitudes.isEmpty()) {
            return "<p class=\"vacio\">" + e(vacio) + "</p>";
        }
        StringBuilder t = new StringBuilder("<table class=\"tabla responsiva\"><thead><tr><th>Folio</th><th>Registro</th>"
                + "<th>Laboratorio</th><th>Equipo</th><th>Falla</th><th>Prioridad</th><th>Estado</th><th>Técnico</th></tr></thead><tbody>");
        for (Solicitud s : solicitudes) {
            t.append("<tr><td data-etiqueta=\"Folio\"><a href=\"/solicitudes/").append(e(s.getFolio())).append("\">")
             .append(e(s.getFolio())).append("</a></td>")
             .append("<td data-etiqueta=\"Registro\">").append(Html.fecha(s.getFechaRegistro())).append("</td>")
             .append("<td data-etiqueta=\"Laboratorio\">").append(e(c.catalogos().nombreLaboratorio(s.getLaboratorioId()))).append("</td>")
             .append("<td data-etiqueta=\"Equipo\">").append(e(c.catalogos().nombreEquipo(s.getEquipoId()))).append("</td>")
             .append("<td data-etiqueta=\"Falla\">").append(e(c.catalogos().nombreTipo(s.getTipoFallaId()))).append("</td>")
             .append("<td data-etiqueta=\"Prioridad\">").append(prioridad(s.getPrioridad())).append("</td>")
             .append("<td data-etiqueta=\"Estado\">").append(estado(s.getEstado())).append("</td>")
             .append("<td data-etiqueta=\"Técnico\">").append(e(c.usuarios().nombreDe(s.getTecnicoId()))).append("</td></tr>");
        }
        return t.append("</tbody></table>").toString();
    }

    // ------------------------------------------------------------------ registro (RF-01, RF-02)

    /**
     * GET /solicitudes/nueva: formulario de registro.
     *
     * @param p petición
     * @return página
     */
    public Respuesta nueva(Peticion p) {
        return Respuesta.html(formulario(p, new DatosNuevaSolicitud("", "", "", "", ""), Map.of()));
    }

    /**
     * POST /solicitudes: registra, o muestra errores, o muestra posibles duplicados.
     *
     * @param p petición
     * @return redirección o página
     */
    public Respuesta registrar(Peticion p) {
        DatosNuevaSolicitud datos = new DatosNuevaSolicitud(p.campo("laboratorio"), p.campo("equipo"), p.campo("tipoFalla"),
                p.campo("descripcion"), p.campo("impacto"));
        boolean distinta = "distinta".equals(p.campo("decision"));
        try {
            ResultadoRegistro r = c.solicitudes().registrar(p.usuario(), datos, distinta);
            if (!r.seCreo()) {
                return Respuesta.html(paginaDuplicados(p, datos, r.posiblesDuplicados()));
            }
            p.sesion().avisar("exito", "Solicitud " + r.creada().getFolio() + " registrada. Guarde el folio para darle seguimiento.");
            return Respuesta.redirigir("/solicitudes/" + r.creada().getFolio());
        } catch (ErrorDeValidacion ex) {
            return Respuesta.html(422, formulario(p, datos, ex.getErrores()));
        }
    }

    /**
     * POST /solicitudes/{folio}/vincular: «Es la misma falla».
     *
     * @param p petición
     * @return redirección
     */
    public Respuesta vincular(Peticion p) {
        String folio = folio(p);
        try {
            c.solicitudes().vincular(p.usuario(), folio);
            p.sesion().avisar("exito", "Se le vinculó a la solicitud " + folio + "; recibirá sus avisos y no se creó un duplicado.");
        } catch (OperacionNoPermitida ex) {
            p.sesion().avisar("error", ex.getMessage());
            return Respuesta.redirigir("/solicitudes/nueva");
        }
        return Respuesta.redirigir("/solicitudes/" + folio);
    }

    private String formulario(Peticion p, DatosNuevaSolicitud d, Map<String, String> errores) {
        StringBuilder f = new StringBuilder();
        if (!errores.isEmpty()) {
            f.append("<div class=\"aviso aviso-error\" role=\"alert\">Revise los campos marcados: la solicitud no se guardó.</div>");
        }
        f.append("<form method=\"post\" action=\"/solicitudes\" class=\"formulario tarjeta\" novalidate>").append(Html.csrf(p));
        f.append("<label for=\"laboratorio\">Laboratorio <span class=\"obligatorio\">*</span></label>")
         .append("<select id=\"laboratorio\" name=\"laboratorio\" required").append(Html.invalido(errores, "laboratorio")).append(">")
         .append(Html.opcion("", "— Seleccione —", d.laboratorio()));
        for (Laboratorio l : c.catalogos().laboratoriosActivos()) {
            f.append(Html.opcion(l.getId(), l.getNombre() + " · " + l.getUbicacion(), d.laboratorio()));
        }
        f.append("</select>").append(Html.error(errores, "laboratorio"));

        f.append("<label for=\"equipo\">Equipo <span class=\"obligatorio\">*</span></label>")
         .append("<select id=\"equipo\" name=\"equipo\" required").append(Html.invalido(errores, "equipo")).append(">")
         .append(Html.opcion("", "— Seleccione —", d.equipo()))
         .append(Html.opcion(DatosNuevaSolicitud.SIN_EQUIPO, "Sin equipo específico (todo el laboratorio)", d.equipo()));
        Map<Long, List<Equipo>> porLaboratorio = c.catalogos().equiposActivos().stream()
                .collect(Collectors.groupingBy(Equipo::getLaboratorioId));
        for (Laboratorio l : c.catalogos().laboratoriosActivos()) {
            List<Equipo> equipos = porLaboratorio.getOrDefault(l.getId(), List.of());
            if (equipos.isEmpty()) {
                continue;
            }
            f.append("<optgroup label=\"").append(e(l.getNombre())).append("\" data-laboratorio=\"").append(l.getId()).append("\">");
            for (Equipo eq : equipos) {
                f.append(Html.opcion(eq.getId(), eq.getCodigo() + " · " + eq.getDescripcion(), d.equipo()));
            }
            f.append("</optgroup>");
        }
        f.append("</select>").append(Html.error(errores, "equipo"));

        f.append("<label for=\"tipoFalla\">Tipo de falla <span class=\"obligatorio\">*</span></label>")
         .append("<select id=\"tipoFalla\" name=\"tipoFalla\" required").append(Html.invalido(errores, "tipoFalla")).append(">")
         .append(Html.opcion("", "— Seleccione —", d.tipoFalla()));
        for (TipoFalla t : c.catalogos().tiposActivos()) {
            f.append(Html.opcion(t.getId(), t.getNombre(), d.tipoFalla()));
        }
        f.append("</select>").append(Html.error(errores, "tipoFalla"));

        f.append("<label for=\"descripcion\">Descripción de la falla <span class=\"obligatorio\">*</span></label>")
         .append("<textarea id=\"descripcion\" name=\"descripcion\" rows=\"4\" minlength=\"10\" maxlength=\"1000\" required")
         .append(Html.invalido(errores, "descripcion")).append(" placeholder=\"¿Qué ocurre? ¿Desde cuándo? ¿Qué mensaje aparece?\">")
         .append(e(d.descripcion())).append("</textarea>")
         .append("<p class=\"ayuda\">De 10 a 1000 caracteres.</p>").append(Html.error(errores, "descripcion"));

        f.append("<fieldset class=\"impacto\"").append(Html.invalido(errores, "impacto")).append("><legend>¿La falla afecta una clase en curso ")
         .append("o deja el laboratorio completo sin servicio? <span class=\"obligatorio\">*</span></legend>")
         .append(radio("si", "Sí (prioridad Alta)", d.impacto())).append(radio("no", "No", d.impacto()))
         .append("</fieldset>").append(Html.error(errores, "impacto"));
        f.append("<div class=\"botones\"><button type=\"submit\" class=\"boton primario\">Registrar solicitud</button>")
         .append("<a class=\"boton\" href=\"/solicitudes\">Cancelar</a></div></form>");
        return plantilla.pagina(p, "Nueva solicitud", f.toString());
    }

    private static String radio(String valor, String texto, String actual) {
        return "<label class=\"opcion\"><input type=\"radio\" name=\"impacto\" value=\"" + valor + "\""
                + (valor.equalsIgnoreCase(actual == null ? "" : actual.strip()) ? " checked" : "") + "> " + e(texto) + "</label>";
    }

    private String paginaDuplicados(Peticion p, DatosNuevaSolicitud d, List<Solicitud> duplicados) {
        StringBuilder h = new StringBuilder("<div class=\"aviso aviso-advertencia\" role=\"status\">Encontramos ")
                .append(duplicados.size() == 1 ? "una solicitud abierta" : duplicados.size() + " solicitudes abiertas")
                .append(" del mismo laboratorio, equipo y tipo de falla. Revise si es la misma falla antes de registrar otra.</div>");
        for (Solicitud s : duplicados) {
            h.append("<article class=\"tarjeta duplicado\"><h2>").append(e(s.getFolio())).append(" ").append(estado(s.getEstado()))
             .append("</h2><p class=\"meta\">Registrada el ").append(Html.fecha(s.getFechaRegistro())).append(" · ")
             .append(e(c.catalogos().nombreLaboratorio(s.getLaboratorioId()))).append(" · ")
             .append(e(c.catalogos().nombreEquipo(s.getEquipoId()))).append("</p><p>").append(e(s.getDescripcion())).append("</p>")
             .append("<form method=\"post\" action=\"/solicitudes/").append(e(s.getFolio())).append("/vincular\">").append(Html.csrf(p))
             .append("<button type=\"submit\" class=\"boton primario\">Es la misma falla: vincularme a ").append(e(s.getFolio()))
             .append("</button></form></article>");
        }
        h.append("<form method=\"post\" action=\"/solicitudes\" class=\"tarjeta\">").append(Html.csrf(p))
         .append(oculto("laboratorio", d.laboratorio())).append(oculto("equipo", d.equipo())).append(oculto("tipoFalla", d.tipoFalla()))
         .append(oculto("descripcion", d.descripcion())).append(oculto("impacto", d.impacto())).append(oculto("decision", "distinta"))
         .append("<p>¿Es una falla diferente? Su descripción se conservará.</p><div class=\"botones\">")
         .append("<button type=\"submit\" class=\"boton\">Es distinta: registrar de todos modos</button>")
         .append("<a class=\"boton\" href=\"/solicitudes\">Cancelar</a></div></form>");
        return plantilla.pagina(p, "Posibles duplicados", h.toString());
    }

    private static String oculto(String nombre, String valor) {
        return "<input type=\"hidden\" name=\"" + nombre + "\" value=\"" + e(valor) + "\">";
    }

    // ------------------------------------------------------------------ detalle y acciones (RF-03, RF-04, RF-07)

    /**
     * GET /solicitudes/{folio}: datos, historial y acciones permitidas.
     *
     * @param p petición
     * @return página
     */
    public Respuesta detalle(Peticion p) {
        Usuario u = p.usuario();
        Solicitud s = c.solicitudes().consultar(u, folio(p));
        List<EventoHistorial> historial = c.solicitudes().historial(u, s.getFolio());
        List<Vinculacion> vinculados = c.repositorios().solicitudes().vinculaciones(s.getFolio());
        StringBuilder h = new StringBuilder("<p class=\"migas\"><a href=\"/solicitudes\">← Volver a la lista</a></p>");
        h.append("<div class=\"rejilla-2\"><section class=\"tarjeta\"><h2>Datos de la solicitud ").append(estado(s.getEstado()))
         .append("</h2><dl class=\"datos\">")
         .append(dato("Folio", s.getFolio()))
         .append(dato("Solicitante", c.usuarios().nombreDe(s.getSolicitanteId())))
         .append(dato("Registro", Html.fecha(s.getFechaRegistro())))
         .append(dato("Laboratorio", c.catalogos().nombreLaboratorio(s.getLaboratorioId())))
         .append(dato("Equipo", c.catalogos().nombreEquipo(s.getEquipoId())))
         .append(dato("Tipo de falla", c.catalogos().nombreTipo(s.getTipoFallaId())))
         .append(dato("Impacto", s.isAfectaServicio() ? "Sí: afecta una clase o deja el laboratorio sin servicio" : "No"))
         .append("<dt>Prioridad</dt><dd>").append(prioridad(s.getPrioridad())).append("</dd>")
         .append(dato("Técnico responsable", c.usuarios().nombreDe(s.getTecnicoId())))
         .append(dato("Asignación", Html.fecha(s.getFechaAsignacion())))
         .append(dato("Descripción", s.getDescripcion()));
        if (s.getEstado() == EstadoSolicitud.CERRADA) {
            h.append(dato("Cierre", Html.fecha(s.getFechaCierre()) + " por " + c.usuarios().nombreDe(s.getCerradaPorId())))
             .append(dato("Solución", s.getSolucion()));
        }
        if (!vinculados.isEmpty()) {
            h.append(dato("También la reportaron", vinculados.stream().map(v -> c.usuarios().nombreDe(v.usuarioId()))
                    .collect(Collectors.joining(", "))));
        }
        h.append("</dl></section><section class=\"tarjeta\"><h2>Historial</h2><ol class=\"historial\">");
        for (EventoHistorial ev : historial) {
            h.append("<li><span class=\"cuando\">").append(Html.fecha(ev.fecha())).append("</span> <strong>")
             .append(e(ev.tipo().etiqueta())).append("</strong> · ").append(e(c.usuarios().nombreDe(ev.autorId())));
            if (ev.estadoNuevo() != null && ev.estadoAnterior() != ev.estadoNuevo()) {
                h.append(" · ").append(ev.estadoAnterior() == null ? "" : e(ev.estadoAnterior().etiqueta()) + " → ")
                 .append(e(ev.estadoNuevo().etiqueta()));
            }
            if (ev.detalle() != null) {
                h.append("<p>").append(e(ev.detalle())).append("</p>");
            }
            h.append("</li>");
        }
        h.append("</ol></section></div>").append(acciones(p, s));
        return Respuesta.html(plantilla.pagina(p, "Solicitud " + s.getFolio(), h.toString()));
    }

    private String acciones(Peticion p, Solicitud s) {
        Usuario u = p.usuario();
        boolean coordinador = u.getRol() == Rol.COORDINADOR;
        boolean tecnicoAsignado = u.getRol() == Rol.TECNICO && s.getTecnicoId() != null && s.getTecnicoId() == u.getId();
        if (!coordinador && !tecnicoAsignado) {
            return "";
        }
        String base = "/solicitudes/" + e(s.getFolio());
        StringBuilder a = new StringBuilder("<section class=\"tarjeta\"><h2>Acciones</h2><div class=\"rejilla-acciones\">");
        switch (s.getEstado()) {
            case REGISTRADA, ASIGNADA, EN_ATENCION, EN_ESPERA -> {
                if (coordinador) {
                    a.append(formularioAsignar(p, s, base));
                }
                if (tecnicoAsignado) {
                    a.append(formularioEstado(p, s, base));
                }
                a.append("<form method=\"post\" action=\"").append(base).append("/comentario\" class=\"formulario\">").append(Html.csrf(p))
                 .append("<h3>Agregar comentario</h3><label for=\"comentario\">Comentario de avance</label>")
                 .append("<textarea id=\"comentario\" name=\"comentario\" rows=\"2\" maxlength=\"1000\" required></textarea>")
                 .append("<button type=\"submit\" class=\"boton\">Agregar comentario</button></form>");
                if (s.getEstado() != EstadoSolicitud.REGISTRADA) {
                    a.append("<form method=\"post\" action=\"").append(base).append("/cerrar\" class=\"formulario\">").append(Html.csrf(p))
                     .append("<h3>Cerrar solicitud</h3><label for=\"solucion\">Solución aplicada <span class=\"obligatorio\">*</span></label>")
                     .append("<textarea id=\"solucion\" name=\"solucion\" rows=\"3\" minlength=\"10\" maxlength=\"1000\" required></textarea>")
                     .append("<button type=\"submit\" class=\"boton peligro\" data-confirmar=\"¿Cerrar la solicitud ")
                     .append(e(s.getFolio())).append("?\">Cerrar solicitud</button></form>");
                }
            }
            case CERRADA -> a.append("<p class=\"nota\">La solicitud está cerrada; no admite más cambios.</p>");
            default -> throw new IllegalStateException("Estado desconocido");
        }
        return a.append("</div></section>").toString();
    }

    private String formularioAsignar(Peticion p, Solicitud s, String base) {
        StringBuilder f = new StringBuilder("<form method=\"post\" action=\"").append(base).append("/asignar\" class=\"formulario\">")
                .append(Html.csrf(p)).append("<h3>").append(s.getTecnicoId() == null ? "Asignar" : "Reasignar").append("</h3>")
                .append("<label for=\"tecnico\">Técnico responsable</label><select id=\"tecnico\" name=\"tecnico\" required>")
                .append(Html.opcion("", "— Seleccione —", String.valueOf(s.getTecnicoId())));
        for (Usuario t : c.usuarios().tecnicosActivos()) {
            f.append(Html.opcion(t.getId(), t.getNombreCompleto(), String.valueOf(s.getTecnicoId())));
        }
        f.append("</select><label for=\"prioridad\">Prioridad</label>");
        if (s.isAfectaServicio()) {
            f.append("<input type=\"hidden\" name=\"prioridad\" value=\"ALTA\"><p id=\"prioridad\" class=\"nota\">Alta (obligatoria por el impacto, RN-03)</p>");
        } else {
            String actual = s.getPrioridad() == null ? "" : s.getPrioridad().name();
            f.append("<select id=\"prioridad\" name=\"prioridad\" required>").append(Html.opcion("", "— Seleccione —", actual))
             .append(Html.opcion("MEDIA", "Media", actual)).append(Html.opcion("BAJA", "Baja", actual)).append("</select>");
        }
        return f.append("<button type=\"submit\" class=\"boton primario\">Guardar asignación</button></form>").toString();
    }

    private String formularioEstado(Peticion p, Solicitud s, String base) {
        String destino;
        String texto;
        switch (s.getEstado()) {
            case ASIGNADA, EN_ESPERA -> {
                destino = EstadoSolicitud.EN_ATENCION.name();
                texto = "Iniciar / reanudar atención";
            }
            case EN_ATENCION -> {
                destino = EstadoSolicitud.EN_ESPERA.name();
                texto = "Poner en espera";
            }
            default -> {
                return "";
            }
        }
        return "<form method=\"post\" action=\"" + base + "/estado\" class=\"formulario\">" + Html.csrf(p)
                + "<h3>Cambiar estado</h3><input type=\"hidden\" name=\"estado\" value=\"" + destino + "\">"
                + "<label for=\"comentarioEstado\">Comentario (opcional)</label>"
                + "<textarea id=\"comentarioEstado\" name=\"comentario\" rows=\"2\" maxlength=\"1000\"></textarea>"
                + "<button type=\"submit\" class=\"boton primario\">" + e(texto) + "</button></form>";
    }

    /**
     * POST /solicitudes/{folio}/asignar.
     *
     * @param p petición
     * @return redirección al detalle
     */
    public Respuesta asignar(Peticion p) {
        String folio = folio(p);
        return accion(p, folio, "Asignación guardada.", () -> {
            Long tecnico = aLong(p.campo("tecnico"));
            if (tecnico == null) {
                throw ErrorDeValidacion.de("tecnico", "Seleccione un técnico activo.");
            }
            c.solicitudes().asignar(p.usuario(), folio, tecnico, prioridadDe(p.campo("prioridad")));
        });
    }

    /**
     * POST /solicitudes/{folio}/estado.
     *
     * @param p petición
     * @return redirección al detalle
     */
    public Respuesta cambiarEstado(Peticion p) {
        String folio = folio(p);
        return accion(p, folio, "Estado actualizado.", () -> {
            EstadoSolicitud nuevo;
            try {
                nuevo = EstadoSolicitud.valueOf(String.valueOf(p.campo("estado")));
            } catch (IllegalArgumentException ex) {
                throw new OperacionNoPermitida("Estado no válido.");
            }
            c.solicitudes().cambiarEstado(p.usuario(), folio, nuevo, p.campo("comentario"));
        });
    }

    /**
     * POST /solicitudes/{folio}/comentario.
     *
     * @param p petición
     * @return redirección al detalle
     */
    public Respuesta comentar(Peticion p) {
        String folio = folio(p);
        return accion(p, folio, "Comentario agregado.", () -> c.solicitudes().comentar(p.usuario(), folio, p.campo("comentario")));
    }

    /**
     * POST /solicitudes/{folio}/cerrar.
     *
     * @param p petición
     * @return redirección al detalle
     */
    public Respuesta cerrar(Peticion p) {
        String folio = folio(p);
        return accion(p, folio, "Solicitud cerrada.", () -> c.solicitudes().cerrar(p.usuario(), folio, p.campo("solucion")));
    }

    private Respuesta accion(Peticion p, String folio, String exito, Runnable operacion) {
        try {
            operacion.run();
            p.sesion().avisar("exito", exito);
        } catch (ErrorDeValidacion ex) {
            p.sesion().avisar("error", String.join(" ", ex.getErrores().values()));
        } catch (OperacionNoPermitida ex) {
            p.sesion().avisar("error", ex.getMessage());
        }
        return Respuesta.redirigir("/solicitudes/" + folio);
    }

    // ------------------------------------------------------------------ apoyo

    private static String folio(Peticion p) {
        String folio = p.parametro("folio");
        if (folio == null || !folio.matches("SOL-\\d{4}-\\d{4,6}")) {
            throw new NoEncontrado("No existe la solicitud indicada.");
        }
        return folio;
    }

    private static Long aLong(String valor) {
        try {
            return valor == null ? null : Long.valueOf(valor.strip());
        } catch (NumberFormatException ex) {
            return null;
        }
    }

    private static Prioridad prioridadDe(String valor) {
        try {
            return valor == null || valor.isBlank() ? null : Prioridad.valueOf(valor.strip());
        } catch (IllegalArgumentException ex) {
            return null;
        }
    }

    private static String dato(String etiqueta, String valor) {
        return "<dt>" + e(etiqueta) + "</dt><dd>" + e(valor) + "</dd>";
    }

    /**
     * Insignia del estado.
     *
     * @param estado estado
     * @return HTML
     */
    static String estado(EstadoSolicitud estado) {
        return "<span class=\"insignia estado-" + estado.name().toLowerCase().replace('_', '-') + "\">" + e(estado.etiqueta()) + "</span>";
    }

    /**
     * Insignia de prioridad.
     *
     * @param prioridad prioridad o {@code null}
     * @return HTML
     */
    static String prioridad(Prioridad prioridad) {
        return prioridad == null ? "<span class=\"insignia prioridad-sin\">Sin definir</span>"
                : "<span class=\"insignia prioridad-" + prioridad.name().toLowerCase() + "\">" + e(prioridad.etiqueta()) + "</span>";
    }
}
