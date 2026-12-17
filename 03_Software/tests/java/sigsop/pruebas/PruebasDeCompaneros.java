package sigsop.pruebas;

import static sigsop.pruebas.Verificador.esVerdadero;
import static sigsop.pruebas.Verificador.sonIguales;

import java.time.LocalDate;
import java.time.LocalDateTime;
import sigsop.dominio.EstadoSolicitud;
import sigsop.dominio.HorarioAtencion;
import sigsop.dominio.Solicitud;
import sigsop.servicios.FiltroReporte;
import sigsop.servicios.Reporte;

/**
 * Espacio reservado para las pruebas que agreguen los compañeros (issue #37).
 *
 * <p>Cómo agregar una prueba:</p>
 * <ol>
 *   <li>Use un identificador nuevo desde CP-60 y revise que nadie lo haya tomado.</li>
 *   <li>Escriba {@code v.prueba("CP-60", "Qué comprueba (RF-NN)", () -> { ... });}
 *       dentro de {@link #ejecutar(Verificador)}, después de {@code v.grupo}.</li>
 *   <li>Arme los datos con {@code new Escenario()} y compruebe con
 *       {@code Verificador.sonIguales}, {@code contiene} o {@code lanza}.
 *       {@code PruebasDeReglasYReportes} tiene ejemplos.</li>
 *   <li>Ejecute {@code ./scripts/probar.sh} y anote su aportación en COLABORADORES.md.</li>
 * </ol>
 */
final class PruebasDeCompaneros {

    private PruebasDeCompaneros() {
    }

    static void ejecutar(Verificador v) {
        v.grupo("Pruebas de compañeros", "Funcional");

        v.prueba("CP-61", "Los segundos cuentan aunque el intervalo cruce la noche o un domingo: 31 min marcan vencida (RN-03, RF-08)", () -> {
            HorarioAtencion h = HorarioAtencion.estandar();
            sonIguales(31L, h.minutosHabilesEntre(LocalDateTime.of(2026, 12, 7, 20, 50, 30), LocalDateTime.of(2026, 12, 8, 7, 21, 30)),
                    "lunes a martes: 9:30 + 21:30");
            sonIguales(31L, h.minutosHabilesEntre(LocalDateTime.of(2026, 12, 12, 20, 50, 30), LocalDateTime.of(2026, 12, 14, 7, 21, 30)),
                    "sábado a lunes: 9:30 + 21:30, el domingo no cuenta");
            sonIguales(30L, h.minutosHabilesEntre(LocalDateTime.of(2026, 12, 7, 20, 50, 30), LocalDateTime.of(2026, 12, 8, 7, 21, 29)),
                    "un segundo antes todavía son 30 minutos completos");

            Escenario e = new Escenario();
            e.reloj.fijar(LocalDateTime.of(2026, 12, 7, 20, 50, 30));
            Solicitud alta = e.registrar(e.datosConImpacto());
            e.reloj.fijar(LocalDateTime.of(2026, 12, 8, 7, 21, 30));
            e.solicitudes.asignar(e.coordinador, alta.getFolio(), e.tecnico1.getId(), null);
            Reporte r = e.reportes.generar(e.coordinador, FiltroReporte.todos());
            sonIguales(31L, r.filas().get(0).minutosHastaAsignar(), "minutos hasta asignar en el reporte");
            esVerdadero(r.filas().get(0).vencida(), "asignada a los 31 minutos hábiles: vencida");
        });

        v.prueba("CP-62", "El reporte aplica a la vez los seis filtros: cambiar cualquiera excluye la solicitud (RF-08)", () -> {
            Escenario e = new Escenario();
            Solicitud s = e.registrar(e.datosConImpacto());
            e.solicitudes.asignar(e.coordinador, s.getFolio(), e.tecnico1.getId(), null);
            LocalDate dia = LocalDate.of(2026, 12, 7);
            long lab = e.lab2.getId();
            long falla = e.sinRed.getId();
            long tecnico = e.tecnico1.getId();
            EstadoSolicitud asignada = EstadoSolicitud.ASIGNADA;

            sonIguales(1, total(e, new FiltroReporte(dia, dia, lab, falla, tecnico, asignada)), "coinciden los seis criterios");
            sonIguales(0, total(e, new FiltroReporte(dia.plusDays(1), null, lab, falla, tecnico, asignada)), "otra fecha inicial");
            sonIguales(0, total(e, new FiltroReporte(null, dia.minusDays(1), lab, falla, tecnico, asignada)), "otra fecha final");
            sonIguales(0, total(e, new FiltroReporte(dia, dia, e.lab1.getId(), falla, tecnico, asignada)), "otro laboratorio");
            sonIguales(0, total(e, new FiltroReporte(dia, dia, lab, e.noEnciende.getId(), tecnico, asignada)), "otro tipo de falla");
            sonIguales(0, total(e, new FiltroReporte(dia, dia, lab, falla, e.tecnico2.getId(), asignada)), "otro técnico");
            sonIguales(0, total(e, new FiltroReporte(dia, dia, lab, falla, tecnico, EstadoSolicitud.REGISTRADA)), "otro estado");
        });
    }

    private static int total(Escenario e, FiltroReporte filtro) {
        return e.reportes.generar(e.coordinador, filtro).total();
    }
}
