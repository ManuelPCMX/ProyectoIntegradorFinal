package sigsop.web;

import static sigsop.web.Html.e;

import java.util.Map;
import sigsop.config.Contenedor;
import sigsop.dominio.Equipo;
import sigsop.dominio.ErrorDeValidacion;
import sigsop.dominio.Laboratorio;
import sigsop.dominio.NoEncontrado;
import sigsop.dominio.OperacionNoPermitida;
import sigsop.dominio.Rol;
import sigsop.dominio.TipoFalla;
import sigsop.dominio.Usuario;

/** Administración de usuarios, roles y catálogos (RF-09). */
public final class ControladorAdministracion {

    private final Contenedor c;
    private final Plantilla plantilla;
    private final GestorDeSesiones sesiones;

    /**
     * Crea el controlador.
     *
     * @param contenedor servicios
     * @param plantilla  plantilla
     * @param sesiones   gestor de sesiones
     */
    public ControladorAdministracion(Contenedor contenedor, Plantilla plantilla, GestorDeSesiones sesiones) {
        this.c = contenedor;
        this.plantilla = plantilla;
        this.sesiones = sesiones;
    }

    // ------------------------------------------------------------------ usuarios

    /**
     * GET /admin/usuarios.
     *
     * @param p petición
     * @return página
     */
    public Respuesta usuarios(Peticion p) {
        return Respuesta.html(paginaUsuarios(p, Map.of(), Map.of()));
    }

    /**
     * POST /admin/usuarios: alta de usuario.
     *
     * @param p petición
     * @return redirección o página con errores
     */
    public Respuesta crearUsuario(Peticion p) {
        try {
            Usuario u = c.usuarios().crear(p.usuario(), p.campo("usuario"), p.campo("nombre"), p.campo("correo"), p.campo("rol"),
                    p.campo("contrasena"));
            p.sesion().avisar("exito", "Usuario «" + u.getNombreUsuario() + "» creado. Entréguele su contraseña temporal por un medio seguro.");
            return Respuesta.redirigir("/admin/usuarios");
        } catch (ErrorDeValidacion ex) {
            return Respuesta.html(422, paginaUsuarios(p, ex.getErrores(), p.formulario()));
        }
    }

    /**
     * GET /admin/usuarios/{id}: edición de un usuario.
     *
     * @param p petición
     * @return página
     */
    public Respuesta editarUsuario(Peticion p) {
        Usuario u = usuario(p);
        String base = "/admin/usuarios/" + u.getId();
        String cuerpo = "<p class=\"migas\"><a href=\"/admin/usuarios\">← Volver a usuarios</a></p><div class=\"rejilla-2\">"
                + "<section class=\"tarjeta\"><h2>Datos y rol</h2><form method=\"post\" action=\"" + base + "\" class=\"formulario\">" + Html.csrf(p)
                + "<label for=\"nombre\">Nombre completo</label><input id=\"nombre\" name=\"nombre\" required maxlength=\"80\" value=\""
                + e(u.getNombreCompleto()) + "\"><label for=\"correo\">Correo</label><input id=\"correo\" name=\"correo\" type=\"email\" required value=\""
                + e(u.getCorreo()) + "\"><label for=\"rol\">Rol</label>" + selectRol(u.getRol().name())
                + "<button type=\"submit\" class=\"boton primario\">Guardar cambios</button></form></section>"
                + "<section class=\"tarjeta\"><h2>Cuenta</h2><p>Estado: <strong>" + (u.isActivo() ? "Activa" : "Dada de baja") + "</strong></p>"
                + "<form method=\"post\" action=\"" + base + "/activo\">" + Html.csrf(p)
                + "<input type=\"hidden\" name=\"activo\" value=\"" + !u.isActivo() + "\"><button type=\"submit\" class=\"boton "
                + (u.isActivo() ? "peligro\" data-confirmar=\"¿Dar de baja a " + e(u.getNombreUsuario()) + "?\">Dar de baja" : "\">Reactivar")
                + "</button></form><h3>Restablecer contraseña</h3><form method=\"post\" action=\"" + base + "/contrasena\" class=\"formulario\">"
                + Html.csrf(p) + "<label for=\"contrasena\">Contraseña temporal</label><input id=\"contrasena\" name=\"contrasena\" type=\"password\""
                + " autocomplete=\"new-password\" required minlength=\"8\" maxlength=\"64\"><button type=\"submit\" class=\"boton\">"
                + "Restablecer y desbloquear</button></form></section></div>";
        return Respuesta.html(plantilla.pagina(p, "Usuario " + u.getNombreUsuario(), cuerpo));
    }

    /**
     * POST /admin/usuarios/{id}: modifica datos y rol.
     *
     * @param p petición
     * @return redirección
     */
    public Respuesta guardarUsuario(Peticion p) {
        Usuario u = usuario(p);
        return accion(p, "/admin/usuarios/" + u.getId(), "Cambios guardados.",
                () -> c.usuarios().modificar(p.usuario(), u.getId(), p.campo("nombre"), p.campo("correo"), p.campo("rol")));
    }

    /**
     * POST /admin/usuarios/{id}/activo: baja lógica o reactivación.
     *
     * @param p petición
     * @return redirección
     */
    public Respuesta activarUsuario(Peticion p) {
        Usuario u = usuario(p);
        boolean activo = Boolean.parseBoolean(p.campo("activo"));
        return accion(p, "/admin/usuarios/" + u.getId(), activo ? "Cuenta reactivada." : "Cuenta dada de baja; su historial se conserva.",
                () -> c.usuarios().cambiarActivo(p.usuario(), u.getId(), activo));
    }

    /**
     * POST /admin/usuarios/{id}/contrasena: restablece la contraseña y cierra las sesiones del usuario.
     * Si el administrador restablece la suya, conserva la sesión desde la que lo hace.
     *
     * @param p petición
     * @return redirección
     */
    public Respuesta restablecer(Peticion p) {
        Usuario u = usuario(p);
        return accion(p, "/admin/usuarios/" + u.getId(), "Contraseña restablecida y cuenta desbloqueada.",
                () -> {
                    c.usuarios().restablecerContrasena(p.usuario(), u.getId(), p.campo("contrasena"));
                    sesiones.cerrarDeUsuario(u.getId(), p.sesion());
                });
    }

    private Usuario usuario(Peticion p) {
        try {
            long id = Long.parseLong(p.parametro("id"));
            return c.repositorios().usuarios().buscarPorId(id).orElseThrow(() -> new NoEncontrado("No existe el usuario."));
        } catch (NumberFormatException ex) {
            throw new NoEncontrado("No existe el usuario.");
        }
    }

    private String paginaUsuarios(Peticion p, Map<String, String> errores, Map<String, String> valores) {
        StringBuilder h = new StringBuilder("<div class=\"desplazable\"><table class=\"tabla\"><thead><tr><th>Usuario</th><th>Nombre</th>"
                + "<th>Correo</th><th>Rol</th><th>Estado</th><th></th></tr></thead><tbody>");
        for (Usuario u : c.usuarios().listar(p.usuario())) {
            h.append("<tr").append(u.isActivo() ? "" : " class=\"inactivo\"").append("><td>").append(e(u.getNombreUsuario()))
             .append("</td><td>").append(e(u.getNombreCompleto())).append("</td><td>").append(e(u.getCorreo())).append("</td><td>")
             .append(e(u.getRol().etiqueta())).append("</td><td>").append(u.isActivo() ? "Activa" : "Baja").append("</td><td>")
             .append("<a href=\"/admin/usuarios/").append(u.getId()).append("\">Editar</a></td></tr>");
        }
        h.append("</tbody></table></div><section class=\"tarjeta\"><h2>Nuevo usuario</h2>");
        if (!errores.isEmpty()) {
            h.append("<div class=\"aviso aviso-error\" role=\"alert\">Revise los campos marcados.</div>");
        }
        h.append("<form method=\"post\" action=\"/admin/usuarios\" class=\"formulario columnas\">").append(Html.csrf(p))
         .append(campo("usuario", "Usuario", "text", valores, errores)).append(campo("nombre", "Nombre completo", "text", valores, errores))
         .append(campo("correo", "Correo", "email", valores, errores))
         .append("<div><label for=\"rol\">Rol</label>").append(selectRol(valores.getOrDefault("rol", "SOLICITANTE")))
         .append(Html.error(errores, "rol")).append("</div>")
         .append(campo("contrasena", "Contraseña temporal", "password", Map.of(), errores))
         .append("<div class=\"botones\"><button type=\"submit\" class=\"boton primario\">Crear usuario</button></div></form></section>");
        return plantilla.pagina(p, "Usuarios", h.toString());
    }

    private static String campo(String nombre, String etiqueta, String tipo, Map<String, String> valores, Map<String, String> errores) {
        return "<div><label for=\"" + nombre + "\">" + e(etiqueta) + "</label><input id=\"" + nombre + "\" name=\"" + nombre
                + "\" type=\"" + tipo + "\" required" + Html.invalido(errores, nombre)
                + ("password".equals(tipo) ? " autocomplete=\"new-password\"" : " value=\"" + e(valores.get(nombre)) + "\"")
                + ">" + Html.error(errores, nombre) + "</div>";
    }

    private static String selectRol(String actual) {
        StringBuilder s = new StringBuilder("<select id=\"rol\" name=\"rol\" required>");
        for (Rol r : Rol.values()) {
            s.append(Html.opcion(r.name(), r.etiqueta(), actual));
        }
        return s.append("</select>").toString();
    }

    // ------------------------------------------------------------------ catálogos

    /**
     * GET /admin/catalogos.
     *
     * @param p petición
     * @return página
     */
    public Respuesta catalogos(Peticion p) {
        StringBuilder h = new StringBuilder("<section class=\"tarjeta\"><h2>Laboratorios</h2>")
                .append(tablaInicio("Nombre", "Ubicación"));
        for (Laboratorio l : c.catalogos().laboratorios()) {
            h.append(fila(p, "laboratorio", l.getId(), l.getNombre(), l.getUbicacion(), l.isActivo()));
        }
        h.append("</tbody></table></div>").append(alta(p, "laboratorio", "Nombre", "Ubicación", null)).append("</section>")
         .append("<section class=\"tarjeta\"><h2>Equipos</h2>").append(tablaInicio("Código", "Descripción"));
        for (Equipo eq : c.catalogos().equipos()) {
            h.append(fila(p, "equipo", eq.getId(), eq.getCodigo(), eq.getDescripcion() + " · " + c.catalogos().nombreLaboratorio(eq.getLaboratorioId()),
                    eq.isActivo()));
        }
        StringBuilder labs = new StringBuilder("<select name=\"laboratorio\" aria-label=\"Laboratorio\" required>")
                .append(Html.opcion("", "Laboratorio…", ""));
        c.catalogos().laboratoriosActivos().forEach(l -> labs.append(Html.opcion(l.getId(), l.getNombre(), "")));
        h.append("</tbody></table></div>").append(alta(p, "equipo", "Código", "Descripción", labs.append("</select>").toString()))
         .append("</section><section class=\"tarjeta\"><h2>Tipos de falla</h2>").append(tablaInicio("Nombre", ""));
        for (TipoFalla t : c.catalogos().tiposDeFalla()) {
            h.append(fila(p, "tipo", t.getId(), t.getNombre(), null, t.isActivo()));
        }
        h.append("</tbody></table></div>").append(alta(p, "tipo", "Nombre", null, null)).append("</section>");
        return Respuesta.html(plantilla.pagina(p, "Catálogos", h.toString()));
    }

    private static String tablaInicio(String nombre, String detalle) {
        return "<div class=\"desplazable\"><table class=\"tabla compacta\"><thead><tr><th>" + e(nombre) + "</th><th>" + e(detalle)
                + "</th><th>Estado</th><th>Acciones</th></tr></thead><tbody>";
    }

    private static String fila(Peticion p, String catalogo, long id, String nombre, String detalle, boolean activo) {
        String base = "/admin/catalogos/" + catalogo + "/" + id;
        String formulario = "editar-" + catalogo + "-" + id;
        return "<tr" + (activo ? "" : " class=\"inactivo\"") + "><td><input form=\"" + formulario + "\" name=\"nombre\" aria-label=\"Nombre\""
                + " required maxlength=\"60\" value=\"" + e(nombre) + "\"></td><td>"
                + (detalle == null ? "" : "<input form=\"" + formulario + "\" name=\"detalle\" aria-label=\"Detalle\" maxlength=\"120\" value=\""
                + e("equipo".equals(catalogo) ? detalle.substring(0, detalle.lastIndexOf(" · ")) : detalle) + "\">"
                + ("equipo".equals(catalogo) ? "<span class=\"meta\">" + e(detalle.substring(detalle.lastIndexOf(" · ") + 3)) + "</span>" : ""))
                + "</td><td>" + (activo ? "Activo" : "Baja") + "</td><td class=\"acciones-fila\">"
                + "<form id=\"" + formulario + "\" method=\"post\" action=\"" + base + "\">" + Html.csrf(p)
                + "<button type=\"submit\" class=\"boton pequeno\">Guardar</button></form>"
                + "<form method=\"post\" action=\"" + base + "/activo\">" + Html.csrf(p) + "<input type=\"hidden\" name=\"activo\" value=\""
                + !activo + "\"><button type=\"submit\" class=\"boton pequeno\">" + (activo ? "Dar de baja" : "Reactivar") + "</button></form></td></tr>";
    }

    private static String alta(Peticion p, String catalogo, String nombre, String detalle, String extra) {
        return "<form method=\"post\" action=\"/admin/catalogos/" + catalogo + "\" class=\"alta-catalogo\">" + Html.csrf(p)
                + (extra == null ? "" : extra)
                + "<input name=\"nombre\" required maxlength=\"60\" placeholder=\"" + e(nombre) + "\" aria-label=\"" + e(nombre) + "\">"
                + (detalle == null ? "" : "<input name=\"detalle\" maxlength=\"120\" placeholder=\"" + e(detalle) + "\" aria-label=\"" + e(detalle) + "\">")
                + "<button type=\"submit\" class=\"boton primario pequeno\">Agregar</button></form>";
    }

    /**
     * POST /admin/catalogos/{catalogo}: alta.
     *
     * @param p petición
     * @return redirección
     */
    public Respuesta agregar(Peticion p) {
        String catalogo = p.parametro("catalogo");
        return accion(p, "/admin/catalogos", "Elemento agregado.", () -> {
            switch (catalogo) {
                case "laboratorio" -> c.catalogos().agregarLaboratorio(p.usuario(), p.campo("nombre"), p.campo("detalle"));
                case "equipo" -> c.catalogos().agregarEquipo(p.usuario(), p.campo("laboratorio"), p.campo("nombre"), p.campo("detalle"));
                case "tipo" -> c.catalogos().agregarTipo(p.usuario(), p.campo("nombre"));
                default -> throw new NoEncontrado("Catálogo inexistente.");
            }
        });
    }

    /**
     * POST /admin/catalogos/{catalogo}/{id}: modificación.
     *
     * @param p petición
     * @return redirección
     */
    public Respuesta modificar(Peticion p) {
        return accion(p, "/admin/catalogos", "Cambios guardados.", () -> c.catalogos().modificar(p.usuario(), p.parametro("catalogo"),
                idDe(p), p.campo("nombre"), p.campo("detalle")));
    }

    /**
     * POST /admin/catalogos/{catalogo}/{id}/activo: baja lógica o reactivación.
     *
     * @param p petición
     * @return redirección
     */
    public Respuesta activar(Peticion p) {
        return accion(p, "/admin/catalogos", "Estado actualizado.", () -> c.catalogos().cambiarActivo(p.usuario(), p.parametro("catalogo"),
                idDe(p), Boolean.parseBoolean(p.campo("activo"))));
    }

    private static long idDe(Peticion p) {
        try {
            return Long.parseLong(p.parametro("id"));
        } catch (NumberFormatException ex) {
            throw new NoEncontrado("Elemento inexistente.");
        }
    }

    private static Respuesta accion(Peticion p, String destino, String exito, Runnable operacion) {
        try {
            operacion.run();
            p.sesion().avisar("exito", exito);
        } catch (ErrorDeValidacion ex) {
            p.sesion().avisar("error", String.join(" ", ex.getErrores().values()));
        } catch (OperacionNoPermitida ex) {
            p.sesion().avisar("error", ex.getMessage());
        }
        return Respuesta.redirigir(destino);
    }
}
