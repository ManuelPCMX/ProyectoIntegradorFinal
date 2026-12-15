package sigsop.notificaciones;

import java.time.LocalDateTime;
import sigsop.dominio.Solicitud;

/**
 * Hecho relevante en el ciclo de vida de una solicitud que debe notificarse (RF-05).
 *
 * @param tipo      tipo de hecho
 * @param solicitud solicitud afectada (estado ya actualizado)
 * @param fecha     fecha y hora del hecho
 */
public record EventoDeSolicitud(Tipo tipo, Solicitud solicitud, LocalDateTime fecha) {

    /** Hechos que RF-05 exige notificar al solicitante. */
    public enum Tipo {
        /** La solicitud se registró. */
        REGISTRADA,
        /** La solicitud se asignó o reasignó a un técnico. */
        ASIGNADA,
        /** La solicitud se cerró con solución. */
        CERRADA
    }
}
