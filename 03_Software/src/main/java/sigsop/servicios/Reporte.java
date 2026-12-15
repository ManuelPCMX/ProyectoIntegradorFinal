package sigsop.servicios;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import sigsop.dominio.EstadoSolicitud;
import sigsop.dominio.Prioridad;

/**
 * Resultado del reporte de atención (RF-08).
 *
 * @param filas            solicitudes que cumplen el filtro
 * @param porEstado        totales por estado
 * @param porLaboratorio   totales por laboratorio
 * @param porTipo          totales por tipo de falla
 * @param porTecnico       totales por técnico
 * @param vencidas         solicitudes de prioridad Alta vencidas (RN-03)
 * @param generadoEn       fecha y hora de generación
 */
public record Reporte(List<Fila> filas, Map<String, Long> porEstado, Map<String, Long> porLaboratorio,
                      Map<String, Long> porTipo, Map<String, Long> porTecnico, long vencidas,
                      LocalDateTime generadoEn) {

    /** @return total de solicitudes del reporte */
    public int total() {
        return filas.size();
    }

    /**
     * Renglón del reporte.
     *
     * @param folio                folio
     * @param fechaRegistro        fecha de registro
     * @param laboratorio          nombre del laboratorio
     * @param equipo               código del equipo
     * @param tipoFalla            tipo de falla
     * @param prioridad            prioridad (puede ser {@code null})
     * @param estado               estado actual
     * @param tecnico              técnico asignado o «—»
     * @param minutosHastaAsignar  minutos hábiles entre registro y asignación (o hasta ahora si no se asignó)
     * @param vencida              {@code true} si es Alta y superó el límite de RN-03
     */
    public record Fila(String folio, LocalDateTime fechaRegistro, String laboratorio, String equipo, String tipoFalla,
                       Prioridad prioridad, EstadoSolicitud estado, String tecnico, long minutosHastaAsignar,
                       boolean vencida) {
    }
}
