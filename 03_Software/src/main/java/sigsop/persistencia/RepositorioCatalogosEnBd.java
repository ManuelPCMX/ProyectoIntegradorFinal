package sigsop.persistencia;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;
import sigsop.dominio.Equipo;
import sigsop.dominio.Laboratorio;
import sigsop.dominio.TipoFalla;

/** Catálogos guardados en las tablas {@code laboratorios}, {@code equipos} y {@code tipos_falla}. */
public final class RepositorioCatalogosEnBd implements RepositorioCatalogos {

    private static final String LABORATORIOS = "SELECT id, nombre, ubicacion, activo FROM laboratorios ";
    private static final String EQUIPOS = "SELECT id, laboratorio_id, codigo, descripcion, activo FROM equipos ";
    private static final String TIPOS = "SELECT id, nombre, activo FROM tipos_falla ";

    private final BaseDeDatos bd;

    /**
     * Crea el repositorio.
     *
     * @param bd base de datos
     */
    public RepositorioCatalogosEnBd(BaseDeDatos bd) {
        this.bd = bd;
    }

    @Override
    public List<Laboratorio> laboratorios() {
        return bd.consultar(LABORATORIOS + "ORDER BY id", RepositorioCatalogosEnBd::leerLaboratorio);
    }

    @Override
    public List<Equipo> equipos() {
        return bd.consultar(EQUIPOS + "ORDER BY id", RepositorioCatalogosEnBd::leerEquipo);
    }

    @Override
    public List<TipoFalla> tiposDeFalla() {
        return bd.consultar(TIPOS + "ORDER BY id", RepositorioCatalogosEnBd::leerTipo);
    }

    @Override
    public Optional<Laboratorio> laboratorio(long id) {
        return bd.buscar(LABORATORIOS + "WHERE id = ?", RepositorioCatalogosEnBd::leerLaboratorio, id);
    }

    @Override
    public Optional<Equipo> equipo(long id) {
        return bd.buscar(EQUIPOS + "WHERE id = ?", RepositorioCatalogosEnBd::leerEquipo, id);
    }

    @Override
    public Optional<TipoFalla> tipoDeFalla(long id) {
        return bd.buscar(TIPOS + "WHERE id = ?", RepositorioCatalogosEnBd::leerTipo, id);
    }

    @Override
    public Laboratorio guardar(Laboratorio l) {
        if (l.getId() == 0) {
            l.setId(bd.insertar("INSERT INTO laboratorios (nombre, ubicacion, activo) VALUES (?, ?, ?)", l.getNombre(),
                    l.getUbicacion(), l.isActivo()));
        } else {
            bd.actualizar("UPDATE laboratorios SET nombre = ?, ubicacion = ?, activo = ? WHERE id = ?", l.getNombre(),
                    l.getUbicacion(), l.isActivo(), l.getId());
        }
        return l;
    }

    @Override
    public Equipo guardar(Equipo e) {
        if (e.getId() == 0) {
            e.setId(bd.insertar("INSERT INTO equipos (laboratorio_id, codigo, descripcion, activo) VALUES (?, ?, ?, ?)",
                    e.getLaboratorioId(), e.getCodigo(), e.getDescripcion(), e.isActivo()));
        } else {
            bd.actualizar("UPDATE equipos SET codigo = ?, descripcion = ?, activo = ? WHERE id = ?", e.getCodigo(),
                    e.getDescripcion(), e.isActivo(), e.getId());
        }
        return e;
    }

    @Override
    public TipoFalla guardar(TipoFalla t) {
        if (t.getId() == 0) {
            t.setId(bd.insertar("INSERT INTO tipos_falla (nombre, activo) VALUES (?, ?)", t.getNombre(), t.isActivo()));
        } else {
            bd.actualizar("UPDATE tipos_falla SET nombre = ?, activo = ? WHERE id = ?", t.getNombre(), t.isActivo(), t.getId());
        }
        return t;
    }

    private static Laboratorio leerLaboratorio(ResultSet r) throws SQLException {
        return new Laboratorio(r.getLong("id"), r.getString("nombre"), r.getString("ubicacion"), r.getBoolean("activo"));
    }

    private static Equipo leerEquipo(ResultSet r) throws SQLException {
        return new Equipo(r.getLong("id"), r.getLong("laboratorio_id"), r.getString("codigo"), r.getString("descripcion"),
                r.getBoolean("activo"));
    }

    private static TipoFalla leerTipo(ResultSet r) throws SQLException {
        return new TipoFalla(r.getLong("id"), r.getString("nombre"), r.getBoolean("activo"));
    }
}
