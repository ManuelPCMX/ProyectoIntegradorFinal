package sigsop.persistencia;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import sigsop.dominio.EstadoSolicitud;
import sigsop.dominio.EventoHistorial;
import sigsop.dominio.Prioridad;
import sigsop.dominio.Solicitud;
import sigsop.dominio.TipoEvento;
import sigsop.dominio.Vinculacion;

/** Solicitudes guardadas en las tablas {@code solicitudes}, {@code historial} y {@code vinculaciones}. */
public final class RepositorioSolicitudesEnBd implements RepositorioSolicitudes {

    private static final String SOLICITUDES = "SELECT folio, solicitante_id, laboratorio_id, equipo_id, tipo_falla_id, "
            + "descripcion, afecta_servicio, prioridad, estado, tecnico_id, fecha_registro, fecha_asignacion, "
            + "fecha_cierre, solucion, cerrada_por_id FROM solicitudes ";
    private static final String VINCULACIONES = "SELECT folio, usuario_id, fecha FROM vinculaciones ";

    private final BaseDeDatos bd;

    /**
     * Crea el repositorio.
     *
     * @param bd base de datos
     */
    public RepositorioSolicitudesEnBd(BaseDeDatos bd) {
        this.bd = bd;
    }

    @Override
    public Optional<Solicitud> buscar(String folio) {
        return folio == null ? Optional.empty()
                : bd.buscar(SOLICITUDES + "WHERE folio = ?", RepositorioSolicitudesEnBd::leerSolicitud, folio.trim().toUpperCase());
    }

    @Override
    public List<Solicitud> listar() {
        return bd.consultar(SOLICITUDES + "ORDER BY fecha_registro, folio", RepositorioSolicitudesEnBd::leerSolicitud);
    }

    @Override
    public List<Solicitud> abiertas(long laboratorioId, long tipoFallaId) {
        return bd.consultar(SOLICITUDES + "WHERE laboratorio_id = ? AND tipo_falla_id = ? AND estado <> ? "
                + "ORDER BY fecha_registro, folio", RepositorioSolicitudesEnBd::leerSolicitud, laboratorioId, tipoFallaId,
                EstadoSolicitud.CERRADA);
    }

    @Override
    public void guardar(Solicitud s) {
        bd.realizar(() -> {
            // Los datos del registro no cambian: solo se actualizan los de seguimiento.
            int filas = bd.actualizar("UPDATE solicitudes SET prioridad = ?, estado = ?, tecnico_id = ?, fecha_asignacion = ?, "
                    + "fecha_cierre = ?, solucion = ?, cerrada_por_id = ? WHERE folio = ?", s.getPrioridad(), s.getEstado(),
                    s.getTecnicoId(), s.getFechaAsignacion(), s.getFechaCierre(), s.getSolucion(), s.getCerradaPorId(),
                    s.getFolio());
            if (filas == 0) {
                insertar(s);
            }
        });
    }

    private void insertar(Solicitud s) {
        bd.actualizar("INSERT INTO solicitudes (folio, solicitante_id, laboratorio_id, equipo_id, tipo_falla_id, "
                + "descripcion, afecta_servicio, prioridad, estado, tecnico_id, fecha_registro, fecha_asignacion, "
                + "fecha_cierre, solucion, cerrada_por_id) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)",
                s.getFolio(), s.getSolicitanteId(), s.getLaboratorioId(), s.getEquipoId(), s.getTipoFallaId(),
                s.getDescripcion(), s.isAfectaServicio(), s.getPrioridad(), s.getEstado(), s.getTecnicoId(),
                s.getFechaRegistro(), s.getFechaAsignacion(), s.getFechaCierre(), s.getSolucion(), s.getCerradaPorId());
    }

    @Override
    public String siguienteFolio(int anio) {
        String prefijo = "SOL-" + anio + "-";
        int mayor = bd.buscar("SELECT MAX(CAST(SUBSTRING(folio FROM 10) AS INTEGER)) FROM solicitudes WHERE folio LIKE ?",
                r -> r.getInt(1), prefijo + "%").orElse(0);
        return prefijo + String.format("%04d", mayor + 1);
    }

    @Override
    public EventoHistorial agregarEvento(EventoHistorial e) {
        return e.conId(bd.insertar("INSERT INTO historial (folio, fecha, autor_id, tipo, estado_anterior, estado_nuevo, "
                + "detalle) VALUES (?, ?, ?, ?, ?, ?, ?)", e.folio(), e.fecha(), e.autorId(), e.tipo(), e.estadoAnterior(),
                e.estadoNuevo(), e.detalle()));
    }

    @Override
    public List<EventoHistorial> historial(String folio) {
        return bd.consultar("SELECT id, folio, fecha, autor_id, tipo, estado_anterior, estado_nuevo, detalle FROM historial "
                + "WHERE folio = ? ORDER BY fecha, id", RepositorioSolicitudesEnBd::leerEvento, folio);
    }

    @Override
    public void agregarVinculacion(Vinculacion v) {
        bd.actualizar("INSERT INTO vinculaciones (folio, usuario_id, fecha) VALUES (?, ?, ?)", v.folio(), v.usuarioId(), v.fecha());
    }

    @Override
    public List<Vinculacion> vinculaciones(String folio) {
        return bd.consultar(VINCULACIONES + "WHERE folio = ? ORDER BY fecha, usuario_id",
                RepositorioSolicitudesEnBd::leerVinculacion, folio);
    }

    @Override
    public List<Vinculacion> vinculacionesDeUsuario(long usuarioId) {
        return bd.consultar(VINCULACIONES + "WHERE usuario_id = ? ORDER BY fecha, folio",
                RepositorioSolicitudesEnBd::leerVinculacion, usuarioId);
    }

    private static Solicitud leerSolicitud(ResultSet r) throws SQLException {
        Solicitud s = new Solicitud(r.getString("folio"), r.getLong("solicitante_id"), r.getLong("laboratorio_id"),
                r.getObject("equipo_id", Long.class), r.getLong("tipo_falla_id"), r.getString("descripcion"),
                r.getBoolean("afecta_servicio"), fecha(r, "fecha_registro"));
        s.restaurar(EstadoSolicitud.valueOf(r.getString("estado")), enumeracion(Prioridad.class, r, "prioridad"),
                r.getObject("tecnico_id", Long.class), fecha(r, "fecha_asignacion"), fecha(r, "fecha_cierre"),
                r.getString("solucion"), r.getObject("cerrada_por_id", Long.class));
        return s;
    }

    private static EventoHistorial leerEvento(ResultSet r) throws SQLException {
        return new EventoHistorial(r.getLong("id"), r.getString("folio"), fecha(r, "fecha"), r.getLong("autor_id"),
                TipoEvento.valueOf(r.getString("tipo")), enumeracion(EstadoSolicitud.class, r, "estado_anterior"),
                enumeracion(EstadoSolicitud.class, r, "estado_nuevo"), r.getString("detalle"));
    }

    private static Vinculacion leerVinculacion(ResultSet r) throws SQLException {
        return new Vinculacion(r.getString("folio"), r.getLong("usuario_id"), fecha(r, "fecha"));
    }

    private static LocalDateTime fecha(ResultSet r, String columna) throws SQLException {
        return r.getObject(columna, LocalDateTime.class);
    }

    private static <E extends Enum<E>> E enumeracion(Class<E> tipo, ResultSet r, String columna) throws SQLException {
        String valor = r.getString(columna);
        return valor == null ? null : Enum.valueOf(tipo, valor);
    }
}
