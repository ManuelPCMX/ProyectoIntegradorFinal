package sigsop.persistencia;

import java.util.List;
import java.util.Optional;
import sigsop.dominio.Usuario;

/** Puerto de persistencia de usuarios (patrón Repository). */
public interface RepositorioUsuarios {

    /**
     * Busca por identificador.
     *
     * @param id identificador
     * @return el usuario, si existe
     */
    Optional<Usuario> buscarPorId(long id);

    /**
     * Busca por nombre de inicio de sesión, sin distinguir mayúsculas.
     *
     * @param nombreUsuario nombre de usuario
     * @return el usuario, si existe
     */
    Optional<Usuario> buscarPorNombreUsuario(String nombreUsuario);

    /** @return todos los usuarios ordenados por id */
    List<Usuario> listar();

    /**
     * Inserta (si el id es 0, asigna uno nuevo) o actualiza un usuario.
     *
     * @param usuario usuario a guardar
     * @return el usuario guardado
     */
    Usuario guardar(Usuario usuario);
}
