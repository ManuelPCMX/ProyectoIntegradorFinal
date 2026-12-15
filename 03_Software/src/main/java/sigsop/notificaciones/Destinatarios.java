package sigsop.notificaciones;

import java.util.LinkedHashSet;
import java.util.Set;
import sigsop.dominio.Solicitud;
import sigsop.dominio.Vinculacion;
import sigsop.persistencia.RepositorioSolicitudes;

/** Calcula quién debe recibir el aviso: el solicitante y los usuarios vinculados (RF-02, RF-05). */
final class Destinatarios {

    private Destinatarios() {
    }

    static Set<Long> de(Solicitud solicitud, RepositorioSolicitudes solicitudes) {
        Set<Long> ids = new LinkedHashSet<>();
        ids.add(solicitud.getSolicitanteId());
        for (Vinculacion v : solicitudes.vinculaciones(solicitud.getFolio())) {
            ids.add(v.usuarioId());
        }
        return ids;
    }

    static String asunto(EventoDeSolicitud evento) {
        String folio = evento.solicitud().getFolio();
        return switch (evento.tipo()) {
            case REGISTRADA -> "Solicitud " + folio + " registrada";
            case ASIGNADA -> "Solicitud " + folio + " asignada";
            case CERRADA -> "Solicitud " + folio + " cerrada";
        };
    }

    static String mensaje(EventoDeSolicitud evento) {
        Solicitud s = evento.solicitud();
        String base = "Folio " + s.getFolio() + " · estado: " + s.getEstado().etiqueta() + ".";
        return switch (evento.tipo()) {
            case REGISTRADA -> base + " Su reporte fue recibido y está pendiente de asignación.";
            case ASIGNADA -> base + " Un técnico ya es responsable de atender su reporte"
                    + (s.getPrioridad() == null ? "." : " (prioridad " + s.getPrioridad().etiqueta() + ").");
            case CERRADA -> base + " Solución registrada: " + s.getSolucion();
        };
    }
}
