package sigsop.pruebas;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import sigsop.dominio.Equipo;
import sigsop.dominio.HorarioAtencion;
import sigsop.dominio.Laboratorio;
import sigsop.dominio.Rol;
import sigsop.dominio.Solicitud;
import sigsop.dominio.TipoFalla;
import sigsop.dominio.Usuario;
import sigsop.notificaciones.NotificadorEnAplicacion;
import sigsop.notificaciones.NotificadorPorCorreo;
import sigsop.notificaciones.PublicadorDeEventos;
import sigsop.persistencia.RepositorioCatalogos;
import sigsop.persistencia.RepositorioCatalogosEnMemoria;
import sigsop.persistencia.RepositorioNotificaciones;
import sigsop.persistencia.RepositorioNotificacionesEnMemoria;
import sigsop.persistencia.RepositorioSolicitudes;
import sigsop.persistencia.RepositorioSolicitudesEnMemoria;
import sigsop.persistencia.RepositorioUsuarios;
import sigsop.persistencia.RepositorioUsuariosEnMemoria;
import sigsop.persistencia.Transacciones;
import sigsop.servicios.CifradorDeContrasenas;
import sigsop.servicios.DatosNuevaSolicitud;
import sigsop.servicios.ServicioAutenticacion;
import sigsop.servicios.ServicioCatalogos;
import sigsop.servicios.ServicioReportes;
import sigsop.servicios.ServicioSolicitudes;
import sigsop.servicios.ServicioUsuarios;

/**
 * Escenario de pruebas con repositorios en memoria, reloj controlable (lunes
 * 2026-12-07 08:00) y datos mínimos: dos laboratorios activos y uno inactivo,
 * equipos, tipos de falla y un usuario por rol.
 */
final class Escenario {

    static final String CONTRASENA = "Prueba2026";

    final RelojAjustable reloj = new RelojAjustable(LocalDateTime.of(2026, 12, 7, 8, 0));
    final RepositorioUsuarios repoUsuarios = new RepositorioUsuariosEnMemoria();
    final RepositorioCatalogos repoCatalogos = new RepositorioCatalogosEnMemoria();
    final RepositorioSolicitudes repoSolicitudes = new RepositorioSolicitudesEnMemoria();
    final RepositorioNotificaciones repoNotificaciones = new RepositorioNotificacionesEnMemoria();
    final CifradorDeContrasenas cifrador = new CifradorDeContrasenas(1_000);
    final Path buzon;

    final ServicioSolicitudes solicitudes;
    final ServicioAutenticacion autenticacion;
    final ServicioUsuarios usuarios;
    final ServicioCatalogos catalogos;
    final ServicioReportes reportes;

    final Laboratorio lab1;
    final Laboratorio lab2;
    final Laboratorio labInactivo;
    final Equipo pc1Lab1;
    final Equipo pc1Lab2;
    final TipoFalla noEnciende;
    final TipoFalla sinRed;
    final Usuario admin;
    final Usuario coordinador;
    final Usuario tecnico1;
    final Usuario tecnico2;
    final Usuario docente;
    final Usuario alumno;

    Escenario() {
        try {
            buzon = Files.createTempDirectory("sigsop-buzon").resolve("correos.txt");
        } catch (IOException e) {
            throw new IllegalStateException(e);
        }
        lab1 = repoCatalogos.guardar(new Laboratorio(0, "Laboratorio 1", "Edificio A", true));
        lab2 = repoCatalogos.guardar(new Laboratorio(0, "Laboratorio 2", "Edificio A", true));
        labInactivo = repoCatalogos.guardar(new Laboratorio(0, "Laboratorio Viejo", "Edificio C", false));
        pc1Lab1 = repoCatalogos.guardar(new Equipo(0, lab1.getId(), "L1-PC01", "Escritorio", true));
        pc1Lab2 = repoCatalogos.guardar(new Equipo(0, lab2.getId(), "L2-PC12", "Escritorio", true));
        noEnciende = repoCatalogos.guardar(new TipoFalla(0, "No enciende", true));
        sinRed = repoCatalogos.guardar(new TipoFalla(0, "Sin conexión a red", true));

        admin = usuario("admin", "Admin General", Rol.ADMINISTRADOR);
        coordinador = usuario("coord", "Laura Coordinadora", Rol.COORDINADOR);
        tecnico1 = usuario("tec1", "Carlos Técnico", Rol.TECNICO);
        tecnico2 = usuario("tec2", "Ana Técnica", Rol.TECNICO);
        docente = usuario("docente", "Jorge Docente", Rol.SOLICITANTE);
        alumno = usuario("alumno", "Valeria Alumna", Rol.SOLICITANTE);

        PublicadorDeEventos publicador = new PublicadorDeEventos();
        publicador.suscribir(new NotificadorEnAplicacion(repoNotificaciones, repoSolicitudes));
        publicador.suscribir(new NotificadorPorCorreo(buzon, repoUsuarios, repoSolicitudes));
        solicitudes = new ServicioSolicitudes(repoSolicitudes, repoCatalogos, repoUsuarios,
                Transacciones.SIN_TRANSACCION, publicador, reloj);
        autenticacion = new ServicioAutenticacion(repoUsuarios, cifrador, reloj, 5, 15);
        usuarios = new ServicioUsuarios(repoUsuarios, cifrador);
        catalogos = new ServicioCatalogos(repoCatalogos);
        reportes = new ServicioReportes(repoSolicitudes, catalogos, usuarios, HorarioAtencion.estandar(), 30, reloj);
    }

    private Usuario usuario(String nombre, String completo, Rol rol) {
        return repoUsuarios.guardar(new Usuario(0, nombre, completo, nombre + "@laboratorios.local", rol,
                cifrador.cifrar(CONTRASENA), true));
    }

    /** Datos válidos para el laboratorio 1, equipo L1-PC01, falla «No enciende», sin impacto. */
    DatosNuevaSolicitud datosValidos() {
        return new DatosNuevaSolicitud(String.valueOf(lab1.getId()), String.valueOf(pc1Lab1.getId()),
                String.valueOf(noEnciende.getId()), "El equipo no enciende al presionar el botón.", "no");
    }

    /** Datos válidos con impacto («Sí») en el laboratorio 2, sin equipo específico, falla «Sin red». */
    DatosNuevaSolicitud datosConImpacto() {
        return new DatosNuevaSolicitud(String.valueOf(lab2.getId()), DatosNuevaSolicitud.SIN_EQUIPO,
                String.valueOf(sinRed.getId()), "Ningún equipo tiene internet durante la clase.", "si");
    }

    /** Registra una solicitud válida a nombre del docente. */
    Solicitud registrar(DatosNuevaSolicitud datos) {
        return solicitudes.registrar(docente, datos, true).creada();
    }
}
