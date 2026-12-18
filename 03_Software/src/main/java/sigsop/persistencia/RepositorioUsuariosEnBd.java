package sigsop.persistencia;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;
import sigsop.dominio.Rol;
import sigsop.dominio.Usuario;

/** Usuarios guardados en la tabla {@code usuarios}. */
public final class RepositorioUsuariosEnBd implements RepositorioUsuarios {

    private static final String SELECCION = "SELECT id, usuario, nombre, correo, rol, hash_contrasena, activo, "
            + "intentos_fallidos, bloqueado_hasta FROM usuarios ";

    private final BaseDeDatos bd;

    /**
     * Crea el repositorio.
     *
     * @param bd base de datos
     */
    public RepositorioUsuariosEnBd(BaseDeDatos bd) {
        this.bd = bd;
    }

    @Override
    public Optional<Usuario> buscarPorId(long id) {
        return bd.buscar(SELECCION + "WHERE id = ?", RepositorioUsuariosEnBd::leer, id);
    }

    @Override
    public Optional<Usuario> buscarPorNombreUsuario(String nombreUsuario) {
        return nombreUsuario == null ? Optional.empty()
                : bd.buscar(SELECCION + "WHERE LOWER(usuario) = LOWER(?)", RepositorioUsuariosEnBd::leer, nombreUsuario.trim());
    }

    @Override
    public List<Usuario> listar() {
        return bd.consultar(SELECCION + "ORDER BY id", RepositorioUsuariosEnBd::leer);
    }

    @Override
    public Usuario guardar(Usuario u) {
        if (u.getId() == 0) {
            u.setId(bd.insertar("INSERT INTO usuarios (usuario, nombre, correo, rol, hash_contrasena, activo, "
                    + "intentos_fallidos, bloqueado_hasta) VALUES (?, ?, ?, ?, ?, ?, ?, ?)", u.getNombreUsuario(),
                    u.getNombreCompleto(), u.getCorreo(), u.getRol(), u.getHashContrasena(), u.isActivo(),
                    u.getIntentosFallidos(), u.getBloqueadoHasta()));
        } else {
            bd.actualizar("UPDATE usuarios SET nombre = ?, correo = ?, rol = ?, hash_contrasena = ?, activo = ?, "
                    + "intentos_fallidos = ?, bloqueado_hasta = ? WHERE id = ?", u.getNombreCompleto(), u.getCorreo(),
                    u.getRol(), u.getHashContrasena(), u.isActivo(), u.getIntentosFallidos(), u.getBloqueadoHasta(),
                    u.getId());
        }
        return u;
    }

    @Override
    public Optional<Usuario> modificar(long id, Consumer<Usuario> cambio) {
        return bd.ejecutar(() -> {
            // FOR UPDATE aparta la fila: otro cambio al mismo usuario espera a que este termine.
            Optional<Usuario> usuario = bd.buscar(SELECCION + "WHERE id = ? FOR UPDATE", RepositorioUsuariosEnBd::leer, id);
            usuario.ifPresent(u -> {
                cambio.accept(u);
                guardar(u);
            });
            return usuario;
        });
    }

    private static Usuario leer(ResultSet r) throws SQLException {
        Usuario u = new Usuario(r.getLong("id"), r.getString("usuario"), r.getString("nombre"), r.getString("correo"),
                Rol.valueOf(r.getString("rol")), r.getString("hash_contrasena"), r.getBoolean("activo"));
        u.setIntentosFallidos(r.getInt("intentos_fallidos"));
        u.setBloqueadoHasta(r.getObject("bloqueado_hasta", LocalDateTime.class));
        return u;
    }
}
