package sigsop.persistencia;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import java.util.function.Consumer;
import sigsop.dominio.Usuario;

/** Repositorio de usuarios en memoria (pruebas). */
public class RepositorioUsuariosEnMemoria implements RepositorioUsuarios {

    private final Map<Long, Usuario> usuarios = new ConcurrentHashMap<>();
    private final AtomicLong secuencia = new AtomicLong();

    @Override
    public Optional<Usuario> buscarPorId(long id) {
        return Optional.ofNullable(usuarios.get(id));
    }

    @Override
    public Optional<Usuario> buscarPorNombreUsuario(String nombreUsuario) {
        if (nombreUsuario == null) {
            return Optional.empty();
        }
        return usuarios.values().stream()
                .filter(u -> u.getNombreUsuario().equalsIgnoreCase(nombreUsuario.trim()))
                .findFirst();
    }

    @Override
    public List<Usuario> listar() {
        List<Usuario> lista = new ArrayList<>(usuarios.values());
        lista.sort(Comparator.comparingLong(Usuario::getId));
        return lista;
    }

    @Override
    public synchronized Usuario guardar(Usuario usuario) {
        if (usuario.getId() == 0) {
            usuario.setId(secuencia.incrementAndGet());
        } else {
            secuencia.accumulateAndGet(usuario.getId(), Math::max);
        }
        usuarios.put(usuario.getId(), usuario);
        return usuario;
    }

    @Override
    public synchronized Optional<Usuario> modificar(long id, Consumer<Usuario> cambio) {
        Optional<Usuario> usuario = buscarPorId(id);
        usuario.ifPresent(cambio);
        return usuario;
    }
}
