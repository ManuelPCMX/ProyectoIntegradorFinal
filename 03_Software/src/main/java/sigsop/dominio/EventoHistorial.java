package sigsop.dominio;

import java.time.LocalDateTime;

/**
 * Entrada inmutable del historial de una solicitud (RF-04, RF-06): quién hizo qué,
 * cuándo y con qué cambio de estado.
 *
 * @param id             identificador (0 si aún no se guarda)
 * @param folio          folio de la solicitud
 * @param fecha          fecha y hora del evento
 * @param autorId        usuario que lo originó
 * @param tipo           tipo de evento
 * @param estadoAnterior estado antes del evento (puede ser {@code null})
 * @param estadoNuevo    estado después del evento (puede ser {@code null})
 * @param detalle        comentario, solución o descripción del cambio
 */
public record EventoHistorial(long id, String folio, LocalDateTime fecha, long autorId, TipoEvento tipo,
                              EstadoSolicitud estadoAnterior, EstadoSolicitud estadoNuevo, String detalle) {

    /**
     * Devuelve una copia con el identificador asignado.
     *
     * @param nuevoId identificador
     * @return evento con id
     */
    public EventoHistorial conId(long nuevoId) {
        return new EventoHistorial(nuevoId, folio, fecha, autorId, tipo, estadoAnterior, estadoNuevo, detalle);
    }
}
