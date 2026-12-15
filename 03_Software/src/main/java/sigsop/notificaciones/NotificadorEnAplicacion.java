package sigsop.notificaciones;

import sigsop.dominio.Notificacion;
import sigsop.persistencia.RepositorioNotificaciones;
import sigsop.persistencia.RepositorioSolicitudes;

/** Oyente que guarda un aviso visible en la sección «Notificaciones» de cada destinatario. */
public final class NotificadorEnAplicacion implements OyenteDeSolicitudes {

    private final RepositorioNotificaciones notificaciones;
    private final RepositorioSolicitudes solicitudes;

    /**
     * Crea el oyente.
     *
     * @param notificaciones repositorio de notificaciones
     * @param solicitudes    repositorio de solicitudes (para obtener vinculados)
     */
    public NotificadorEnAplicacion(RepositorioNotificaciones notificaciones, RepositorioSolicitudes solicitudes) {
        this.notificaciones = notificaciones;
        this.solicitudes = solicitudes;
    }

    @Override
    public void alOcurrir(EventoDeSolicitud evento) {
        for (long usuarioId : Destinatarios.de(evento.solicitud(), solicitudes)) {
            notificaciones.guardar(new Notificacion(0, usuarioId, evento.solicitud().getFolio(), evento.fecha(),
                    Destinatarios.asunto(evento), Destinatarios.mensaje(evento), false));
        }
    }
}
