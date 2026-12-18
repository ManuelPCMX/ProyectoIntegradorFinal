package sigsop.persistencia;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;
import sigsop.dominio.Notificacion;

/** Avisos guardados en la tabla {@code notificaciones}. */
public final class RepositorioNotificacionesEnBd implements RepositorioNotificaciones {

    private final BaseDeDatos bd;

    /**
     * Crea el repositorio.
     *
     * @param bd base de datos
     */
    public RepositorioNotificacionesEnBd(BaseDeDatos bd) {
        this.bd = bd;
    }

    @Override
    public Notificacion guardar(Notificacion n) {
        if (n.getId() == 0) {
            n.setId(bd.insertar("INSERT INTO notificaciones (usuario_id, folio, fecha, asunto, mensaje, leida) "
                    + "VALUES (?, ?, ?, ?, ?, ?)", n.getUsuarioId(), n.getFolio(), n.getFecha(), n.getAsunto(),
                    n.getMensaje(), n.isLeida()));
        } else {
            bd.actualizar("UPDATE notificaciones SET leida = ? WHERE id = ?", n.isLeida(), n.getId());
        }
        return n;
    }

    @Override
    public List<Notificacion> deUsuario(long usuarioId) {
        return bd.consultar("SELECT id, usuario_id, folio, fecha, asunto, mensaje, leida FROM notificaciones "
                + "WHERE usuario_id = ? ORDER BY fecha DESC, id DESC", RepositorioNotificacionesEnBd::leer, usuarioId);
    }

    @Override
    public long contarSinLeer(long usuarioId) {
        return bd.buscar("SELECT COUNT(*) FROM notificaciones WHERE usuario_id = ? AND NOT leida", r -> r.getLong(1),
                usuarioId).orElse(0L);
    }

    private static Notificacion leer(ResultSet r) throws SQLException {
        return new Notificacion(r.getLong("id"), r.getLong("usuario_id"), r.getString("folio"),
                r.getObject("fecha", LocalDateTime.class), r.getString("asunto"), r.getString("mensaje"), r.getBoolean("leida"));
    }
}
