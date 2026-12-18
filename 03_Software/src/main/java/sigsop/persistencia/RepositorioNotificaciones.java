package sigsop.persistencia;

import java.util.List;
import sigsop.dominio.Notificacion;

/** Puerto de persistencia de notificaciones dentro de la aplicación. */
public interface RepositorioNotificaciones {

    /**
     * Inserta o actualiza una notificación.
     *
     * @param notificacion notificación
     * @return la notificación guardada
     */
    Notificacion guardar(Notificacion notificacion);

    /**
     * @param usuarioId destinatario
     * @return notificaciones del usuario, de la más reciente a la más antigua
     */
    List<Notificacion> deUsuario(long usuarioId);

    /**
     * @param usuarioId destinatario
     * @return cuántas notificaciones no ha leído
     */
    long contarSinLeer(long usuarioId);
}
