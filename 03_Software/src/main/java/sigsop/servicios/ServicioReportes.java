package sigsop.servicios;

import java.time.Clock;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.function.Function;
import sigsop.dominio.EstadoSolicitud;
import sigsop.dominio.HorarioAtencion;
import sigsop.dominio.Prioridad;
import sigsop.dominio.Rol;
import sigsop.dominio.Solicitud;
import sigsop.dominio.Usuario;
import sigsop.persistencia.RepositorioSolicitudes;

/**
 * Reportes de atención para la coordinación (RF-08): filtra por periodo,
 * laboratorio, tipo de falla, técnico y estado; calcula totales y marca como
 * «vencidas» las solicitudes Alta que superan el tiempo de asignación de RN-03,
 * contado en minutos hábiles del horario de atención.
 */
public final class ServicioReportes {

    private static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private final RepositorioSolicitudes solicitudes;
    private final ServicioCatalogos catalogos;
    private final ServicioUsuarios usuarios;
    private final HorarioAtencion horario;
    private final int minutosMaximosAsignacion;
    private final Clock reloj;

    /**
     * Crea el servicio.
     *
     * @param solicitudes              repositorio de solicitudes
     * @param catalogos                servicio de catálogos (nombres)
     * @param usuarios                 servicio de usuarios (nombres)
     * @param horario                  horario de atención
     * @param minutosMaximosAsignacion límite de RN-03 (30)
     * @param reloj                    reloj del sistema
     */
    public ServicioReportes(RepositorioSolicitudes solicitudes, ServicioCatalogos catalogos, ServicioUsuarios usuarios,
                            HorarioAtencion horario, int minutosMaximosAsignacion, Clock reloj) {
        this.solicitudes = solicitudes;
        this.catalogos = catalogos;
        this.usuarios = usuarios;
        this.horario = horario;
        this.minutosMaximosAsignacion = minutosMaximosAsignacion;
        this.reloj = reloj;
    }

    /**
     * Genera el reporte.
     *
     * @param actor  coordinador
     * @param filtro criterios
     * @return reporte con filas y totales
     */
    public Reporte generar(Usuario actor, FiltroReporte filtro) {
        Permisos.exigirRol(actor, Rol.COORDINADOR);
        LocalDateTime ahora = LocalDateTime.now(reloj);
        List<Reporte.Fila> filas = solicitudes.listar().stream()
                .filter(s -> cumple(s, filtro))
                .map(s -> fila(s, ahora))
                .toList();
        Map<String, Long> porEstado = new LinkedHashMap<>();
        for (EstadoSolicitud e : EstadoSolicitud.values()) {
            porEstado.put(e.etiqueta(), filas.stream().filter(f -> f.estado() == e).count());
        }
        return new Reporte(filas, porEstado, contar(filas, Reporte.Fila::laboratorio), contar(filas, Reporte.Fila::tipoFalla),
                contar(filas, Reporte.Fila::tecnico), filas.stream().filter(Reporte.Fila::vencida).count(), ahora);
    }

    /**
     * Indica si una solicitud de prioridad Alta está vencida (RN-03).
     *
     * @param s     solicitud
     * @param ahora instante de referencia para las no asignadas
     * @return {@code true} si superó el límite de minutos hábiles
     */
    public boolean estaVencida(Solicitud s, LocalDateTime ahora) {
        return s.getPrioridad() == Prioridad.ALTA && minutosHastaAsignar(s, ahora) > minutosMaximosAsignacion;
    }

    /**
     * Exporta el reporte a CSV (UTF-8 con BOM para Excel). Neutraliza la inyección de
     * fórmulas: las celdas que empiezan con = + - @ se prefijan con apóstrofo.
     *
     * @param reporte reporte generado
     * @return contenido CSV
     */
    public String exportarCsv(Reporte reporte) {
        StringBuilder csv = new StringBuilder("﻿");
        csv.append("Folio,Fecha de registro,Laboratorio,Equipo,Tipo de falla,Prioridad,Estado,Técnico,"
                + "Minutos hábiles hasta asignar,Vencida (RN-03)\r\n");
        for (Reporte.Fila f : reporte.filas()) {
            csv.append(String.join(",", celda(f.folio()), celda(FORMATO_FECHA.format(f.fechaRegistro())),
                    celda(f.laboratorio()), celda(f.equipo()), celda(f.tipoFalla()),
                    celda(f.prioridad() == null ? "Sin definir" : f.prioridad().etiqueta()), celda(f.estado().etiqueta()),
                    celda(f.tecnico()), Long.toString(f.minutosHastaAsignar()), f.vencida() ? "Sí" : "No")).append("\r\n");
        }
        csv.append("\r\nTotal,").append(reporte.total()).append("\r\nVencidas,").append(reporte.vencidas()).append("\r\n");
        return csv.toString();
    }

    private boolean cumple(Solicitud s, FiltroReporte f) {
        return (f.desde() == null || !s.getFechaRegistro().toLocalDate().isBefore(f.desde()))
                && (f.hasta() == null || !s.getFechaRegistro().toLocalDate().isAfter(f.hasta()))
                && (f.laboratorioId() == null || s.getLaboratorioId() == f.laboratorioId())
                && (f.tipoFallaId() == null || s.getTipoFallaId() == f.tipoFallaId())
                && (f.tecnicoId() == null || f.tecnicoId().equals(s.getTecnicoId()))
                && (f.estado() == null || s.getEstado() == f.estado());
    }

    private Reporte.Fila fila(Solicitud s, LocalDateTime ahora) {
        return new Reporte.Fila(s.getFolio(), s.getFechaRegistro(), catalogos.nombreLaboratorio(s.getLaboratorioId()),
                catalogos.nombreEquipo(s.getEquipoId()), catalogos.nombreTipo(s.getTipoFallaId()), s.getPrioridad(),
                s.getEstado(), s.getTecnicoId() == null ? "Sin asignar" : usuarios.nombreDe(s.getTecnicoId()),
                minutosHastaAsignar(s, ahora), estaVencida(s, ahora));
    }

    private long minutosHastaAsignar(Solicitud s, LocalDateTime ahora) {
        LocalDateTime fin = s.getFechaAsignacion() != null ? s.getFechaAsignacion() : ahora;
        return horario.minutosHabilesEntre(s.getFechaRegistro(), fin);
    }

    private static Map<String, Long> contar(List<Reporte.Fila> filas, Function<Reporte.Fila, String> clave) {
        Map<String, Long> totales = new TreeMap<>();
        filas.forEach(f -> totales.merge(clave.apply(f), 1L, Long::sum));
        return totales;
    }

    private static String celda(String valor) {
        String v = valor == null ? "" : valor;
        if (!v.isEmpty() && "=+-@\t\r".indexOf(v.charAt(0)) >= 0) {
            v = "'" + v;
        }
        return "\"" + v.replace("\"", "\"\"") + "\"";
    }
}
