package sigsop.pruebas;

import static sigsop.pruebas.Verificador.contiene;
import static sigsop.pruebas.Verificador.esVerdadero;
import static sigsop.pruebas.Verificador.lanza;
import static sigsop.pruebas.Verificador.sonIguales;

import java.time.LocalDate;
import java.time.LocalDateTime;
import sigsop.dominio.AccesoDenegado;
import sigsop.dominio.EstadoSolicitud;
import sigsop.dominio.HorarioAtencion;
import sigsop.dominio.Prioridad;
import sigsop.dominio.Solicitud;
import sigsop.servicios.DatosNuevaSolicitud;
import sigsop.servicios.FiltroReporte;
import sigsop.servicios.Reporte;

/** Pruebas de la regla de tiempo de asignación (RN-03) y de los reportes (RF-08). */
final class PruebasDeReglasYReportes {

    private PruebasDeReglasYReportes() {
    }

    static void ejecutar(Verificador v) {
        v.grupo("Horario de atención y RN-03", "Unitaria");

        v.prueba("CP-17", "Minutos hábiles: límite 30/31, fuera de horario, fin de jornada y domingo no cuentan (RN-03)", () -> {
            HorarioAtencion h = HorarioAtencion.estandar();
            LocalDateTime lunes9 = LocalDateTime.of(2026, 12, 7, 9, 0);
            sonIguales(30L, h.minutosHabilesEntre(lunes9, lunes9.plusMinutes(30)), "30 minutos dentro del horario");
            sonIguales(31L, h.minutosHabilesEntre(lunes9, lunes9.plusMinutes(31)), "31 minutos dentro del horario");
            sonIguales(0L, h.minutosHabilesEntre(lunes9, lunes9), "mismo instante");
            sonIguales(0L, h.minutosHabilesEntre(lunes9, lunes9.minusMinutes(5)), "intervalo invertido");
            sonIguales(20L, h.minutosHabilesEntre(LocalDateTime.of(2026, 12, 7, 20, 50), LocalDateTime.of(2026, 12, 8, 7, 10)),
                    "10 min antes del cierre + 10 min tras la apertura");
            sonIguales(15L, h.minutosHabilesEntre(LocalDateTime.of(2026, 12, 12, 20, 45), LocalDateTime.of(2026, 12, 13, 23, 0)),
                    "sábado 20:45 a domingo: solo cuentan 15 minutos del sábado");
            sonIguales(10L, h.minutosHabilesEntre(LocalDateTime.of(2026, 12, 13, 10, 0), LocalDateTime.of(2026, 12, 14, 7, 10)),
                    "domingo no cuenta; lunes desde las 7:00");
            sonIguales(0L, h.minutosHabilesEntre(LocalDateTime.of(2026, 12, 7, 5, 0), LocalDateTime.of(2026, 12, 7, 6, 59)),
                    "madrugada fuera de horario");
            lanza(IllegalArgumentException.class, () -> new HorarioAtencion(h.getDias(), h.getFin(), h.getInicio()));
        });

        v.grupo("Reportes de atención (CU-07)", "Integración");

        v.prueba("CP-18", "El reporte filtra por periodo, laboratorio, técnico y estado; totales coinciden y marca vencidas (RF-08, EA-06)", () -> {
            Escenario e = new Escenario();
            Solicitud altaATiempo = e.registrar(e.datosConImpacto());
            e.reloj.avanzarMinutos(30);
            e.solicitudes.asignar(e.coordinador, altaATiempo.getFolio(), e.tecnico1.getId(), null);
            Solicitud altaVencida = e.solicitudes.registrar(e.alumno, new DatosNuevaSolicitud(String.valueOf(e.lab1.getId()),
                    DatosNuevaSolicitud.SIN_EQUIPO, String.valueOf(e.noEnciende.getId()), "Ningún equipo enciende.", "si"), true).creada();
            e.reloj.avanzarMinutos(31);
            e.solicitudes.asignar(e.coordinador, altaVencida.getFolio(), e.tecnico2.getId(), null);
            Solicitud media = e.registrar(e.datosValidos());
            e.reloj.fijar(LocalDateTime.of(2026, 12, 8, 10, 0));
            Solicitud altaSinAsignar = e.solicitudes.registrar(e.docente, new DatosNuevaSolicitud(String.valueOf(e.lab2.getId()),
                    String.valueOf(e.pc1Lab2.getId()), String.valueOf(e.noEnciende.getId()), "El equipo del docente no enciende.", "si"),
                    true).creada();
            e.reloj.avanzarMinutos(45);

            Reporte todo = e.reportes.generar(e.coordinador, FiltroReporte.todos());
            sonIguales(4, todo.total(), "total");
            sonIguales(2L, todo.vencidas(), "vencidas: asignada a los 31 min y sin asignar tras 45 min");
            esVerdadero(fila(todo, altaVencida).vencida() && fila(todo, altaSinAsignar).vencida(), "marcadas como vencidas");
            esVerdadero(!fila(todo, altaATiempo).vencida(), "asignada exactamente a los 30 min no está vencida");
            sonIguales(30L, fila(todo, altaATiempo).minutosHastaAsignar(), "minutos hasta asignar");
            esVerdadero(!fila(todo, media).vencida(), "prioridad no Alta nunca vence");
            sonIguales(2L, todo.porEstado().get("Asignada"), "totales por estado");
            sonIguales(2L, todo.porEstado().get("Registrada"), "registradas");

            Reporte delDia8 = e.reportes.generar(e.coordinador, new FiltroReporte(LocalDate.of(2026, 12, 8), LocalDate.of(2026, 12, 8),
                    null, null, null, null));
            sonIguales(1, delDia8.total(), "filtro por periodo");
            Reporte deTec2 = e.reportes.generar(e.coordinador, new FiltroReporte(null, null, null, null, e.tecnico2.getId(), null));
            sonIguales(altaVencida.getFolio(), deTec2.filas().get(0).folio(), "filtro por técnico");
            Reporte lab1Registradas = e.reportes.generar(e.coordinador, new FiltroReporte(null, null, e.lab1.getId(), null, null,
                    EstadoSolicitud.REGISTRADA));
            sonIguales(1, lab1Registradas.total(), "filtro combinado laboratorio + estado");
            Reporte sinRed = e.reportes.generar(e.coordinador, new FiltroReporte(null, null, null, e.sinRed.getId(), null, null));
            sonIguales(1, sinRed.total(), "filtro por tipo de falla");
            sonIguales(Long.valueOf(sinRed.total()), sinRed.porTipo().values().stream().mapToLong(Long::longValue).sum(),
                    "los totales por tipo suman el total");
            lanza(AccesoDenegado.class, () -> e.reportes.generar(e.tecnico1, FiltroReporte.todos()));
            lanza(AccesoDenegado.class, () -> e.reportes.generar(e.docente, FiltroReporte.todos()));
        });

        v.prueba("CP-19", "La exportación CSV incluye todas las filas y neutraliza fórmulas (inyección CSV)", () -> {
            Escenario e = new Escenario();
            Solicitud s = e.registrar(new DatosNuevaSolicitud(String.valueOf(e.lab1.getId()), DatosNuevaSolicitud.SIN_EQUIPO,
                    String.valueOf(e.noEnciende.getId()), "=HYPERLINK(\"http://malicioso\") falla", "no"));
            e.solicitudes.asignar(e.coordinador, s.getFolio(), e.tecnico1.getId(), Prioridad.BAJA);
            e.catalogos.modificar(e.admin, "laboratorio", e.lab1.getId(), "=CMD()", "Edificio A");
            String csv = e.reportes.exportarCsv(e.reportes.generar(e.coordinador, FiltroReporte.todos()));
            esVerdadero(csv.startsWith("﻿Folio,"), "BOM y encabezado");
            contiene(csv, "\"'=CMD()\"", "la celda con fórmula se prefija con apóstrofo");
            contiene(csv, "\"" + s.getFolio() + "\"", "incluye el folio");
            contiene(csv, "Total,1", "total al final");
        });
    }

    private static Reporte.Fila fila(Reporte r, Solicitud s) {
        return r.filas().stream().filter(f -> f.folio().equals(s.getFolio())).findFirst().orElseThrow();
    }
}
