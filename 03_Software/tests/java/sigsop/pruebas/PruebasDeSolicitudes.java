package sigsop.pruebas;

import static sigsop.pruebas.Verificador.contiene;
import static sigsop.pruebas.Verificador.esVerdadero;
import static sigsop.pruebas.Verificador.lanza;
import static sigsop.pruebas.Verificador.sonIguales;

import java.nio.file.Files;
import java.time.LocalDateTime;
import java.util.List;
import sigsop.dominio.AccesoDenegado;
import sigsop.dominio.ErrorDeValidacion;
import sigsop.dominio.EstadoSolicitud;
import sigsop.dominio.EventoHistorial;
import sigsop.dominio.Notificacion;
import sigsop.dominio.OperacionNoPermitida;
import sigsop.dominio.Prioridad;
import sigsop.dominio.Solicitud;
import sigsop.dominio.TipoEvento;
import sigsop.servicios.DatosNuevaSolicitud;
import sigsop.servicios.ResultadoRegistro;

/** Pruebas del ciclo de vida de una solicitud: CU-01 a CU-06 (RF-01 a RF-07, RN-01 a RN-04). */
final class PruebasDeSolicitudes {

    private PruebasDeSolicitudes() {
    }

    static void ejecutar(Verificador v) {
        v.grupo("Registro de solicitudes (CU-01)", "Unitaria");

        v.prueba("CP-01", "Con datos completos se crea la solicitud con folio único y estado «Registrada» (RF-01)", () -> {
            Escenario e = new Escenario();
            Solicitud s1 = e.registrar(e.datosValidos());
            Solicitud s2 = e.registrar(e.datosConImpacto());
            sonIguales("SOL-2026-0001", s1.getFolio(), "folio de la primera solicitud");
            sonIguales("SOL-2026-0002", s2.getFolio(), "folio consecutivo");
            sonIguales(EstadoSolicitud.REGISTRADA, s1.getEstado(), "estado inicial");
            sonIguales(LocalDateTime.of(2026, 12, 7, 8, 0), s1.getFechaRegistro(), "fecha de registro");
            sonIguales(null, s2.getEquipoId(), "«sin equipo específico» se guarda como null");
            sonIguales(2, e.repoSolicitudes.listar().size(), "solicitudes guardadas");
        });

        v.prueba("CP-02", "Si faltan datos obligatorios no se guarda y se indica cada campo faltante (RN-01, A1)", () -> {
            Escenario e = new Escenario();
            ErrorDeValidacion error = lanza(ErrorDeValidacion.class, () ->
                    e.solicitudes.registrar(e.docente, new DatosNuevaSolicitud("", "", "", "   ", ""), false));
            sonIguales(List.of("laboratorio", "equipo", "tipoFalla", "descripcion", "impacto"),
                    List.copyOf(error.getErrores().keySet()), "campos con error");
            sonIguales(0, e.repoSolicitudes.listar().size(), "no se guardó nada");
        });

        v.prueba("CP-03", "Rechaza un equipo de otro laboratorio y un laboratorio inactivo (entrada inválida)", () -> {
            Escenario e = new Escenario();
            DatosNuevaSolicitud cruzado = new DatosNuevaSolicitud(String.valueOf(e.lab1.getId()),
                    String.valueOf(e.pc1Lab2.getId()), String.valueOf(e.noEnciende.getId()), "Descripción suficiente.", "no");
            ErrorDeValidacion error = lanza(ErrorDeValidacion.class, () -> e.solicitudes.registrar(e.docente, cruzado, false));
            esVerdadero(error.getErrores().containsKey("equipo"), "debe marcar el equipo");
            DatosNuevaSolicitud inactivo = new DatosNuevaSolicitud(String.valueOf(e.labInactivo.getId()),
                    DatosNuevaSolicitud.SIN_EQUIPO, String.valueOf(e.noEnciende.getId()), "Descripción suficiente.", "no");
            error = lanza(ErrorDeValidacion.class, () -> e.solicitudes.registrar(e.docente, inactivo, false));
            esVerdadero(error.getErrores().containsKey("laboratorio"), "debe marcar el laboratorio inactivo");
            DatosNuevaSolicitud inyeccion = new DatosNuevaSolicitud("1 OR 1=1", "abc", "-5", "Descripción suficiente.", "quizá");
            error = lanza(ErrorDeValidacion.class, () -> e.solicitudes.registrar(e.docente, inyeccion, false));
            sonIguales(4, error.getErrores().size(), "valores no numéricos o fuera de catálogo");
        });

        v.prueba("CP-04", "Condiciones límite de la descripción: 9 y 1001 caracteres se rechazan; 10 y 1000 se aceptan", () -> {
            Escenario e = new Escenario();
            for (int longitud : new int[] {9, 1001}) {
                DatosNuevaSolicitud d = conDescripcion(e, "x".repeat(longitud));
                lanza(ErrorDeValidacion.class, () -> e.solicitudes.registrar(e.docente, d, true));
            }
            for (int longitud : new int[] {10, 1000}) {
                ResultadoRegistro r = e.solicitudes.registrar(e.docente, conDescripcion(e, "y".repeat(longitud)), true);
                esVerdadero(r.seCreo(), "debe aceptar " + longitud + " caracteres");
            }
            ResultadoRegistro espacios = e.solicitudes.registrar(e.docente, conDescripcion(e, "   " + "z".repeat(10) + "   "), true);
            sonIguales("z".repeat(10), espacios.creada().getDescripcion(), "se eliminan espacios al inicio y al final");
        });

        v.grupo("Detección de duplicados (RF-02)", "Integración");

        v.prueba("CP-05", "Con una solicitud abierta de la misma falla se muestran duplicados y se permite vincular", () -> {
            Escenario e = new Escenario();
            Solicitud original = e.registrar(e.datosValidos());
            ResultadoRegistro intento = e.solicitudes.registrar(e.alumno, e.datosValidos(), false);
            esVerdadero(!intento.seCreo(), "no debe crear la solicitud todavía");
            sonIguales(List.of(original.getFolio()), intento.posiblesDuplicados().stream().map(Solicitud::getFolio).toList(),
                    "duplicado detectado");
            e.solicitudes.vincular(e.alumno, original.getFolio());
            e.solicitudes.vincular(e.alumno, original.getFolio());
            sonIguales(1, e.repoSolicitudes.listar().size(), "no se creó otra solicitud");
            sonIguales(1, e.repoSolicitudes.vinculaciones(original.getFolio()).size(), "una sola vinculación (idempotente)");
            esVerdadero(e.repoSolicitudes.historial(original.getFolio()).stream()
                    .anyMatch(h -> h.tipo() == TipoEvento.VINCULACION), "la vinculación queda en el historial");
            ResultadoRegistro otraFalla = e.solicitudes.registrar(e.alumno, e.datosConImpacto(), false);
            esVerdadero(otraFalla.seCreo(), "una falla distinta se registra sin preguntar");
        });

        v.prueba("CP-06", "«Es distinta»: se registra y la decisión queda en el historial; una cerrada no cuenta como duplicado", () -> {
            Escenario e = new Escenario();
            Solicitud original = e.registrar(e.datosValidos());
            Solicitud distinta = e.solicitudes.registrar(e.alumno, e.datosValidos(), true).creada();
            contiene(e.repoSolicitudes.historial(distinta.getFolio()).get(0).detalle(), original.getFolio(),
                    "el historial registra de qué folio es distinta");
            e.solicitudes.asignar(e.coordinador, original.getFolio(), e.tecnico1.getId(), Prioridad.MEDIA);
            e.solicitudes.cerrar(e.tecnico1, original.getFolio(), "Se cambió la fuente de poder.");
            e.solicitudes.asignar(e.coordinador, distinta.getFolio(), e.tecnico1.getId(), Prioridad.BAJA);
            e.solicitudes.cerrar(e.coordinador, distinta.getFolio(), "Era la misma falla, ya atendida.");
            esVerdadero(e.solicitudes.registrar(e.alumno, e.datosValidos(), false).seCreo(),
                    "sin solicitudes abiertas equivalentes no hay duplicados");
            lanza(OperacionNoPermitida.class, () -> e.solicitudes.vincular(e.docente, original.getFolio()));
        });

        v.grupo("Asignación (CU-03)", "Unitaria");

        v.prueba("CP-07", "Al asignar cambia a «Asignada» y registra técnico, prioridad, fecha y hora (RF-03)", () -> {
            Escenario e = new Escenario();
            Solicitud s = e.registrar(e.datosValidos());
            e.reloj.avanzarMinutos(20);
            e.solicitudes.asignar(e.coordinador, s.getFolio(), e.tecnico1.getId(), Prioridad.MEDIA);
            sonIguales(EstadoSolicitud.ASIGNADA, s.getEstado(), "estado");
            sonIguales(e.tecnico1.getId(), s.getTecnicoId(), "técnico");
            sonIguales(Prioridad.MEDIA, s.getPrioridad(), "prioridad");
            sonIguales(LocalDateTime.of(2026, 12, 7, 8, 20), s.getFechaAsignacion(), "fecha de asignación");
            EventoHistorial ultimo = ultimoEvento(e, s);
            sonIguales(TipoEvento.ASIGNACION, ultimo.tipo(), "evento de asignación");
            sonIguales(e.coordinador.getId(), ultimo.autorId(), "autor del evento");
        });

        v.prueba("CP-08", "Con impacto la prioridad es Alta aunque se elija otra; sin impacto no se admite Alta (RN-03)", () -> {
            Escenario e = new Escenario();
            Solicitud conImpacto = e.registrar(e.datosConImpacto());
            sonIguales(Prioridad.ALTA, conImpacto.getPrioridad(), "Alta desde el registro");
            e.solicitudes.asignar(e.coordinador, conImpacto.getFolio(), e.tecnico1.getId(), Prioridad.BAJA);
            sonIguales(Prioridad.ALTA, conImpacto.getPrioridad(), "se mantiene Alta");
            Solicitud sinImpacto = e.registrar(e.datosValidos());
            ErrorDeValidacion error = lanza(ErrorDeValidacion.class, () ->
                    e.solicitudes.asignar(e.coordinador, sinImpacto.getFolio(), e.tecnico1.getId(), Prioridad.ALTA));
            esVerdadero(error.getErrores().containsKey("prioridad"), "error en prioridad");
            lanza(ErrorDeValidacion.class, () ->
                    e.solicitudes.asignar(e.coordinador, sinImpacto.getFolio(), e.tecnico1.getId(), null));
            lanza(ErrorDeValidacion.class, () ->
                    e.solicitudes.asignar(e.coordinador, sinImpacto.getFolio(), e.docente.getId(), Prioridad.MEDIA));
        });

        v.prueba("CP-09", "Solo el coordinador asigna y reasigna; la reasignación queda en el historial (RN-02)", () -> {
            Escenario e = new Escenario();
            Solicitud s = e.registrar(e.datosValidos());
            lanza(AccesoDenegado.class, () -> e.solicitudes.asignar(e.tecnico1, s.getFolio(), e.tecnico1.getId(), Prioridad.MEDIA));
            lanza(AccesoDenegado.class, () -> e.solicitudes.asignar(e.docente, s.getFolio(), e.tecnico1.getId(), Prioridad.MEDIA));
            e.solicitudes.asignar(e.coordinador, s.getFolio(), e.tecnico1.getId(), Prioridad.MEDIA);
            e.solicitudes.cambiarEstado(e.tecnico1, s.getFolio(), EstadoSolicitud.EN_ATENCION, null);
            e.solicitudes.asignar(e.coordinador, s.getFolio(), e.tecnico2.getId(), Prioridad.BAJA);
            sonIguales(e.tecnico2.getId(), s.getTecnicoId(), "nuevo responsable único");
            sonIguales(EstadoSolicitud.EN_ATENCION, s.getEstado(), "la reasignación conserva el estado");
            EventoHistorial ultimo = ultimoEvento(e, s);
            sonIguales(TipoEvento.REASIGNACION, ultimo.tipo(), "evento de reasignación");
            contiene(ultimo.detalle(), "Carlos Técnico", "registra el técnico anterior");
        });

        v.grupo("Seguimiento y cierre (CU-04, CU-05)", "Unitaria");

        v.prueba("CP-10", "El técnico asignado cambia a «En atención» y «En espera» con comentario, autor y fecha (RF-04)", () -> {
            Escenario e = new Escenario();
            Solicitud s = asignada(e);
            e.reloj.avanzarMinutos(5);
            e.solicitudes.cambiarEstado(e.tecnico1, s.getFolio(), EstadoSolicitud.EN_ATENCION, "Reviso la fuente.");
            e.solicitudes.cambiarEstado(e.tecnico1, s.getFolio(), EstadoSolicitud.EN_ESPERA, "Espero la pieza.");
            e.solicitudes.cambiarEstado(e.tecnico1, s.getFolio(), EstadoSolicitud.EN_ATENCION, null);
            e.solicitudes.comentar(e.tecnico1, s.getFolio(), "La pieza llegó.");
            List<EventoHistorial> h = e.repoSolicitudes.historial(s.getFolio());
            EventoHistorial espera = h.get(3);
            sonIguales(EstadoSolicitud.EN_ATENCION, espera.estadoAnterior(), "estado anterior");
            sonIguales(EstadoSolicitud.EN_ESPERA, espera.estadoNuevo(), "estado nuevo");
            sonIguales("Espero la pieza.", espera.detalle(), "comentario");
            sonIguales(e.tecnico1.getId(), espera.autorId(), "autor");
            sonIguales(TipoEvento.COMENTARIO, h.get(h.size() - 1).tipo(), "comentario sin cambio de estado");
        });

        v.prueba("CP-11", "Transiciones no permitidas se rechazan (máquina de estados)", () -> {
            Escenario e = new Escenario();
            Solicitud registrada = e.registrar(e.datosValidos());
            lanza(AccesoDenegado.class, () ->
                    e.solicitudes.cambiarEstado(e.tecnico1, registrada.getFolio(), EstadoSolicitud.EN_ATENCION, null));
            lanza(OperacionNoPermitida.class, () ->
                    e.solicitudes.cerrar(e.coordinador, registrada.getFolio(), "Solución suficiente."));
            Solicitud s = asignada(e);
            lanza(OperacionNoPermitida.class, () -> e.solicitudes.cambiarEstado(e.tecnico1, s.getFolio(), EstadoSolicitud.EN_ESPERA, null));
            lanza(OperacionNoPermitida.class, () -> e.solicitudes.cambiarEstado(e.tecnico1, s.getFolio(), EstadoSolicitud.CERRADA, null));
            lanza(OperacionNoPermitida.class, () -> e.solicitudes.cambiarEstado(e.tecnico1, s.getFolio(), EstadoSolicitud.REGISTRADA, null));
            e.solicitudes.cerrar(e.tecnico1, s.getFolio(), "Se reinstaló el sistema operativo.");
            lanza(OperacionNoPermitida.class, () -> e.solicitudes.cerrar(e.tecnico1, s.getFolio(), "Otra solución más."));
            lanza(OperacionNoPermitida.class, () -> e.solicitudes.comentar(e.tecnico1, s.getFolio(), "Comentario tardío"));
            lanza(OperacionNoPermitida.class, () -> e.solicitudes.asignar(e.coordinador, s.getFolio(), e.tecnico2.getId(), Prioridad.BAJA));
        });

        v.prueba("CP-12", "El técnico ve solo sus solicitudes asignadas y no puede actuar sobre las de otro técnico (RF-04)", () -> {
            Escenario e = new Escenario();
            Solicitud deTec1 = asignada(e);
            Solicitud deTec2 = e.registrar(e.datosConImpacto());
            e.solicitudes.asignar(e.coordinador, deTec2.getFolio(), e.tecnico2.getId(), null);
            Solicitud sinAsignar = e.solicitudes.registrar(e.alumno, conDescripcion(e, "Otra falla del laboratorio."), true).creada();
            sonIguales(List.of(deTec1.getFolio()), e.solicitudes.listarVisibles(e.tecnico1).stream().map(Solicitud::getFolio).toList(),
                    "técnico 1 solo ve la suya");
            lanza(AccesoDenegado.class, () -> e.solicitudes.consultar(e.tecnico1, deTec2.getFolio()));
            lanza(AccesoDenegado.class, () -> e.solicitudes.consultar(e.tecnico1, sinAsignar.getFolio()));
            lanza(AccesoDenegado.class, () -> e.solicitudes.cambiarEstado(e.tecnico1, deTec2.getFolio(), EstadoSolicitud.EN_ATENCION, null));
            lanza(AccesoDenegado.class, () -> e.solicitudes.cerrar(e.tecnico1, deTec2.getFolio(), "Solución suficiente."));
            sonIguales(3, e.solicitudes.listarVisibles(e.coordinador).size(), "el coordinador ve todas");
        });

        v.prueba("CP-13", "No se puede cerrar sin describir la solución (RN-04, EA-04)", () -> {
            Escenario e = new Escenario();
            Solicitud s = asignada(e);
            e.solicitudes.cambiarEstado(e.tecnico1, s.getFolio(), EstadoSolicitud.EN_ATENCION, null);
            for (String solucion : new String[] {null, "", "   ", "corto"}) {
                ErrorDeValidacion error = lanza(ErrorDeValidacion.class, () -> e.solicitudes.cerrar(e.tecnico1, s.getFolio(), solucion));
                esVerdadero(error.getErrores().containsKey("solucion"), "debe pedir la solución");
            }
            sonIguales(EstadoSolicitud.EN_ATENCION, s.getEstado(), "sigue en atención");
        });

        v.prueba("CP-14", "Cierre por técnico asignado o coordinador: guarda solución, fecha, hora y responsable (RF-07)", () -> {
            Escenario e = new Escenario();
            Solicitud s = asignada(e);
            e.reloj.avanzarMinutos(90);
            lanza(AccesoDenegado.class, () -> e.solicitudes.cerrar(e.docente, s.getFolio(), "Se cambió el cable."));
            e.solicitudes.cerrar(e.tecnico1, s.getFolio(), "Se cambió el cable de corriente.");
            sonIguales(EstadoSolicitud.CERRADA, s.getEstado(), "estado");
            sonIguales("Se cambió el cable de corriente.", s.getSolucion(), "solución");
            sonIguales(e.tecnico1.getId(), s.getCerradaPorId(), "responsable");
            sonIguales(LocalDateTime.of(2026, 12, 7, 9, 30), s.getFechaCierre(), "fecha de cierre");
            Solicitud otra = e.registrar(e.datosConImpacto());
            e.solicitudes.asignar(e.coordinador, otra.getFolio(), e.tecnico2.getId(), null);
            e.solicitudes.cerrar(e.coordinador, otra.getFolio(), "Se reinició el enrutador del edificio.");
            sonIguales(e.coordinador.getId(), otra.getCerradaPorId(), "el coordinador también puede cerrar");
        });

        v.grupo("Notificaciones y consulta (CU-06, CU-02)", "Integración");

        v.prueba("CP-15", "Se notifica al solicitante y a los vinculados al registrar, asignar y cerrar (RF-05)", () -> {
            Escenario e = new Escenario();
            Solicitud s = e.registrar(e.datosValidos());
            e.solicitudes.vincular(e.alumno, s.getFolio());
            e.solicitudes.asignar(e.coordinador, s.getFolio(), e.tecnico1.getId(), Prioridad.MEDIA);
            e.solicitudes.cambiarEstado(e.tecnico1, s.getFolio(), EstadoSolicitud.EN_ATENCION, null);
            e.solicitudes.cerrar(e.tecnico1, s.getFolio(), "Se reemplazó la fuente de poder.");
            List<String> asuntos = e.repoNotificaciones.deUsuario(e.docente.getId()).stream().map(Notificacion::getAsunto).toList();
            sonIguales(List.of("Solicitud SOL-2026-0001 cerrada", "Solicitud SOL-2026-0001 asignada",
                    "Solicitud SOL-2026-0001 registrada"), asuntos, "avisos del solicitante (más reciente primero)");
            sonIguales(2, e.repoNotificaciones.deUsuario(e.alumno.getId()).size(), "el vinculado recibe asignación y cierre");
            sonIguales(0, e.repoNotificaciones.deUsuario(e.tecnico1.getId()).size(), "el cambio a En atención no notifica");
            String correos = Files.readString(e.buzon);
            contiene(correos, "To: docente@laboratorios.local", "correo al solicitante");
            contiene(correos, "Subject: Solicitud SOL-2026-0001 cerrada", "correo de cierre");
            contiene(correos, "Solución registrada: Se reemplazó la fuente de poder.", "incluye la solución");
        });

        v.prueba("CP-16", "Un solicitante ve únicamente sus solicitudes y las vinculadas, con historial (RF-06, EA-05)", () -> {
            Escenario e = new Escenario();
            Solicitud a = e.registrar(e.datosValidos());
            Solicitud b = e.registrar(e.datosConImpacto());
            Solicitud deAlumno = e.solicitudes.registrar(e.alumno, conDescripcion(e, "Falla registrada por el alumno."), true).creada();
            sonIguales(List.of(b.getFolio(), a.getFolio()),
                    e.solicitudes.listarVisibles(e.docente).stream().map(Solicitud::getFolio).toList(), "solo las dos del docente");
            lanza(AccesoDenegado.class, () -> e.solicitudes.consultar(e.docente, deAlumno.getFolio()));
            lanza(AccesoDenegado.class, () -> e.solicitudes.historial(e.docente, deAlumno.getFolio()));
            sonIguales(1, e.solicitudes.historial(e.docente, a.getFolio()).size(), "historial visible");
            e.solicitudes.vincular(e.docente, deAlumno.getFolio());
            sonIguales(deAlumno.getFolio(), e.solicitudes.consultar(e.docente, deAlumno.getFolio()).getFolio(),
                    "tras vincularse puede consultarla");
            lanza(AccesoDenegado.class, () -> e.solicitudes.listarVisibles(null));
        });
    }

    static DatosNuevaSolicitud conDescripcion(Escenario e, String descripcion) {
        return new DatosNuevaSolicitud(String.valueOf(e.lab1.getId()), String.valueOf(e.pc1Lab1.getId()),
                String.valueOf(e.sinRed.getId()), descripcion, "no");
    }

    static Solicitud asignada(Escenario e) {
        Solicitud s = e.registrar(e.datosValidos());
        e.solicitudes.asignar(e.coordinador, s.getFolio(), e.tecnico1.getId(), Prioridad.MEDIA);
        return s;
    }

    private static EventoHistorial ultimoEvento(Escenario e, Solicitud s) {
        List<EventoHistorial> h = e.repoSolicitudes.historial(s.getFolio());
        return h.get(h.size() - 1);
    }
}
