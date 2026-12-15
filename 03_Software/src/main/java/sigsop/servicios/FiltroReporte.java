package sigsop.servicios;

import java.time.LocalDate;
import sigsop.dominio.EstadoSolicitud;

/**
 * Criterios del reporte de atención (RF-08). Un valor {@code null} significa «todos».
 *
 * @param desde         fecha inicial de registro (inclusive)
 * @param hasta         fecha final de registro (inclusive)
 * @param laboratorioId laboratorio
 * @param tipoFallaId   tipo de falla
 * @param tecnicoId     técnico asignado
 * @param estado        estado actual
 */
public record FiltroReporte(LocalDate desde, LocalDate hasta, Long laboratorioId, Long tipoFallaId, Long tecnicoId,
                            EstadoSolicitud estado) {

    /** @return filtro sin restricciones */
    public static FiltroReporte todos() {
        return new FiltroReporte(null, null, null, null, null, null);
    }
}
