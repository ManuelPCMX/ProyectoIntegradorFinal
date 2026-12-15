package sigsop.persistencia;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import sigsop.dominio.Notificacion;

/** Repositorio de notificaciones en memoria. */
public class RepositorioNotificacionesEnMemoria implements RepositorioNotificaciones {

    private final Map<Long, Notificacion> notificaciones = new ConcurrentHashMap<>();
    private final AtomicLong secuencia = new AtomicLong();

    @Override
    public synchronized Notificacion guardar(Notificacion notificacion) {
        if (notificacion.getId() == 0) {
            notificacion.setId(secuencia.incrementAndGet());
        } else {
            secuencia.accumulateAndGet(notificacion.getId(), Math::max);
        }
        notificaciones.put(notificacion.getId(), notificacion);
        return notificacion;
    }

    @Override
    public List<Notificacion> deUsuario(long usuarioId) {
        return notificaciones.values().stream().filter(n -> n.getUsuarioId() == usuarioId)
                .sorted(Comparator.comparing(Notificacion::getFecha).thenComparingLong(Notificacion::getId).reversed())
                .toList();
    }

    /** @return todas las notificaciones (para persistirlas) */
    protected List<Notificacion> todas() {
        return notificaciones.values().stream().sorted(Comparator.comparingLong(Notificacion::getId)).toList();
    }
}
