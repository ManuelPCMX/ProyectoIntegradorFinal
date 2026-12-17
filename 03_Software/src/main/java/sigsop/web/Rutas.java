package sigsop.web;

import static sigsop.web.Filtros.autenticado;
import static sigsop.web.Filtros.conCsrf;
import static sigsop.web.Filtros.conRol;

import java.time.Clock;
import sigsop.config.Contenedor;
import sigsop.dominio.Rol;

/**
 * Registro de todas las rutas de la aplicación y de los filtros que protegen a cada
 * una. Es el mapa de control de acceso de SIGSOP-Lab (RNF-03).
 */
public final class Rutas {

    private Rutas() {
    }

    /**
     * Construye el enrutador.
     *
     * @param c        servicios
     * @param sesiones gestor de sesiones
     * @param reloj    reloj
     * @return enrutador con todas las rutas
     */
    public static Enrutador crear(Contenedor c, GestorDeSesiones sesiones, Clock reloj) {
        Plantilla plantilla = new Plantilla(c);
        ControladorSesion sesion = new ControladorSesion(c, plantilla, sesiones);
        ControladorSolicitudes solicitudes = new ControladorSolicitudes(c, plantilla);
        ControladorPanel panel = new ControladorPanel(c, plantilla, solicitudes, reloj);
        ControladorReportes reportes = new ControladorReportes(c, plantilla);
        ControladorAdministracion admin = new ControladorAdministracion(c, plantilla, sesiones);

        return new Enrutador()
                // Públicas
                .agregar("GET", "/login", sesion::formulario)
                .agregar("POST", "/login", conCsrf(sesion::entrar))
                .agregar("GET", "/salud", panel::salud)
                .agregar("GET", "/recursos/{archivo}", panel::recurso)
                // Cualquier usuario autenticado
                .agregar("POST", "/logout", autenticado(conCsrf(sesion::salir)))
                .agregar("GET", "/", autenticado(panel::inicio))
                .agregar("GET", "/cuenta", autenticado(sesion::cuenta))
                .agregar("POST", "/cuenta/contrasena", autenticado(conCsrf(sesion::cambiarContrasena)))
                .agregar("GET", "/notificaciones", autenticado(panel::notificaciones))
                .agregar("POST", "/notificaciones/leidas", autenticado(conCsrf(panel::marcarLeidas)))
                .agregar("GET", "/solicitudes", autenticado(solicitudes::lista))
                .agregar("GET", "/solicitudes/nueva", autenticado(solicitudes::nueva))
                .agregar("POST", "/solicitudes", autenticado(conCsrf(solicitudes::registrar)))
                .agregar("GET", "/solicitudes/{folio}", autenticado(solicitudes::detalle))
                .agregar("POST", "/solicitudes/{folio}/vincular", autenticado(conCsrf(solicitudes::vincular)))
                // Coordinador
                .agregar("POST", "/solicitudes/{folio}/asignar", conRol(conCsrf(solicitudes::asignar), Rol.COORDINADOR))
                .agregar("GET", "/reportes", conRol(reportes::reporte, Rol.COORDINADOR))
                .agregar("GET", "/reportes/exportar.csv", conRol(reportes::exportar, Rol.COORDINADOR))
                // Técnico (y coordinador para comentar y cerrar)
                .agregar("POST", "/solicitudes/{folio}/estado", conRol(conCsrf(solicitudes::cambiarEstado), Rol.TECNICO))
                .agregar("POST", "/solicitudes/{folio}/comentario",
                        conRol(conCsrf(solicitudes::comentar), Rol.TECNICO, Rol.COORDINADOR))
                .agregar("POST", "/solicitudes/{folio}/cerrar", conRol(conCsrf(solicitudes::cerrar), Rol.TECNICO, Rol.COORDINADOR))
                // Administrador
                .agregar("GET", "/admin/usuarios", conRol(admin::usuarios, Rol.ADMINISTRADOR))
                .agregar("POST", "/admin/usuarios", conRol(conCsrf(admin::crearUsuario), Rol.ADMINISTRADOR))
                .agregar("GET", "/admin/usuarios/{id}", conRol(admin::editarUsuario, Rol.ADMINISTRADOR))
                .agregar("POST", "/admin/usuarios/{id}", conRol(conCsrf(admin::guardarUsuario), Rol.ADMINISTRADOR))
                .agregar("POST", "/admin/usuarios/{id}/activo", conRol(conCsrf(admin::activarUsuario), Rol.ADMINISTRADOR))
                .agregar("POST", "/admin/usuarios/{id}/contrasena", conRol(conCsrf(admin::restablecer), Rol.ADMINISTRADOR))
                .agregar("GET", "/admin/catalogos", conRol(admin::catalogos, Rol.ADMINISTRADOR))
                .agregar("POST", "/admin/catalogos/{catalogo}", conRol(conCsrf(admin::agregar), Rol.ADMINISTRADOR))
                .agregar("POST", "/admin/catalogos/{catalogo}/{id}", conRol(conCsrf(admin::modificar), Rol.ADMINISTRADOR))
                .agregar("POST", "/admin/catalogos/{catalogo}/{id}/activo", conRol(conCsrf(admin::activar), Rol.ADMINISTRADOR));
    }
}
