package sigsop.servicios;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import sigsop.dominio.ErrorDeValidacion;
import sigsop.dominio.NoEncontrado;
import sigsop.dominio.OperacionNoPermitida;
import sigsop.dominio.Rol;
import sigsop.dominio.Usuario;
import sigsop.persistencia.RepositorioUsuarios;

/**
 * Administración de usuarios y roles (RF-09). La baja es lógica: el usuario deja de
 * poder iniciar sesión, pero su historial y sus solicitudes se conservan.
 */
public final class ServicioUsuarios {

    private final RepositorioUsuarios usuarios;
    private final CifradorDeContrasenas cifrador;

    /**
     * Crea el servicio.
     *
     * @param usuarios repositorio de usuarios
     * @param cifrador cifrador de contraseñas
     */
    public ServicioUsuarios(RepositorioUsuarios usuarios, CifradorDeContrasenas cifrador) {
        this.usuarios = usuarios;
        this.cifrador = cifrador;
    }

    /**
     * Lista todos los usuarios.
     *
     * @param actor administrador
     * @return usuarios
     */
    public List<Usuario> listar(Usuario actor) {
        Permisos.exigirRol(actor, Rol.ADMINISTRADOR);
        return usuarios.listar();
    }

    /**
     * Técnicos activos (para asignar solicitudes y filtrar reportes).
     *
     * @return técnicos activos
     */
    public List<Usuario> tecnicosActivos() {
        return usuarios.listar().stream().filter(u -> u.getRol() == Rol.TECNICO && u.isActivo()).toList();
    }

    /**
     * Busca un usuario por id (para mostrar nombres).
     *
     * @param id identificador
     * @return nombre completo o «—»
     */
    public String nombreDe(Long id) {
        return id == null ? "—" : usuarios.buscarPorId(id).map(Usuario::getNombreCompleto).orElse("—");
    }

    /**
     * Da de alta un usuario.
     *
     * @param actor              administrador
     * @param nombreUsuario      nombre de inicio de sesión (3 a 30: letras, números, punto, guion)
     * @param nombreCompleto     nombre visible
     * @param correo             correo
     * @param rol                nombre del rol
     * @param contrasenaTemporal contraseña inicial
     * @return usuario creado
     */
    public synchronized Usuario crear(Usuario actor, String nombreUsuario, String nombreCompleto, String correo,
                                      String rol, String contrasenaTemporal) {
        Permisos.exigirRol(actor, Rol.ADMINISTRADOR);
        Map<String, String> errores = new LinkedHashMap<>();
        String usuario = Textos.limpiar(nombreUsuario).toLowerCase();
        if (!usuario.matches("[a-z0-9._-]{3,30}")) {
            errores.put("usuario", "Use de 3 a 30 caracteres: letras, números, punto o guion.");
        } else if (usuarios.buscarPorNombreUsuario(usuario).isPresent()) {
            errores.put("usuario", "Ya existe un usuario con ese nombre.");
        }
        validarDatos(nombreCompleto, correo, rol, errores);
        try {
            ServicioAutenticacion.validarPolitica(contrasenaTemporal);
        } catch (ErrorDeValidacion e) {
            errores.put("contrasena", e.getErrores().get("nueva"));
        }
        if (!errores.isEmpty()) {
            throw new ErrorDeValidacion(errores);
        }
        return usuarios.guardar(new Usuario(0, usuario, Textos.limpiar(nombreCompleto), Textos.limpiar(correo),
                Rol.valueOf(rol), cifrador.cifrar(contrasenaTemporal), true));
    }

    /**
     * Modifica nombre, correo y rol.
     *
     * @param actor          administrador
     * @param id             usuario a modificar
     * @param nombreCompleto nombre visible
     * @param correo         correo
     * @param rol            nombre del rol
     */
    public synchronized void modificar(Usuario actor, long id, String nombreCompleto, String correo, String rol) {
        Permisos.exigirRol(actor, Rol.ADMINISTRADOR);
        Usuario u = obtener(id);
        Map<String, String> errores = new LinkedHashMap<>();
        validarDatos(nombreCompleto, correo, rol, errores);
        if (!errores.isEmpty()) {
            throw new ErrorDeValidacion(errores);
        }
        if (u.getId() == actor.getId() && Rol.valueOf(rol) != Rol.ADMINISTRADOR) {
            throw new OperacionNoPermitida("No puede quitarse a sí mismo el rol de administrador.");
        }
        usuarios.modificar(id, m -> {
            m.setNombreCompleto(Textos.limpiar(nombreCompleto));
            m.setCorreo(Textos.limpiar(correo));
            m.setRol(Rol.valueOf(rol));
        });
    }

    /**
     * Da de baja (lógica) o reactiva una cuenta.
     *
     * @param actor  administrador
     * @param id     usuario
     * @param activo nuevo estado
     */
    public synchronized void cambiarActivo(Usuario actor, long id, boolean activo) {
        Permisos.exigirRol(actor, Rol.ADMINISTRADOR);
        Usuario u = obtener(id);
        if (u.getId() == actor.getId() && !activo) {
            throw new OperacionNoPermitida("No puede darse de baja a sí mismo.");
        }
        usuarios.modificar(id, m -> m.setActivo(activo));
    }

    /**
     * Restablece la contraseña y desbloquea la cuenta.
     *
     * @param actor              administrador
     * @param id                 usuario
     * @param contrasenaTemporal nueva contraseña temporal
     */
    public synchronized void restablecerContrasena(Usuario actor, long id, String contrasenaTemporal) {
        Permisos.exigirRol(actor, Rol.ADMINISTRADOR);
        obtener(id);
        try {
            ServicioAutenticacion.validarPolitica(contrasenaTemporal);
        } catch (ErrorDeValidacion e) {
            throw ErrorDeValidacion.de("contrasena", e.getErrores().get("nueva"));
        }
        String hash = cifrador.cifrar(contrasenaTemporal);
        usuarios.modificar(id, m -> {
            m.setHashContrasena(hash);
            m.setIntentosFallidos(0);
            m.setBloqueadoHasta(null);
        });
    }

    private Usuario obtener(long id) {
        return usuarios.buscarPorId(id).orElseThrow(() -> new NoEncontrado("No existe el usuario " + id + "."));
    }

    private static void validarDatos(String nombreCompleto, String correo, String rol, Map<String, String> errores) {
        String nombre = Textos.limpiar(nombreCompleto);
        if (nombre.length() < 3 || nombre.length() > 80) {
            errores.put("nombre", "Escriba el nombre completo (3 a 80 caracteres).");
        }
        if (!Textos.limpiar(correo).matches("[^@\\s]{1,64}@[^@\\s]{1,190}\\.[A-Za-z]{2,}")) {
            errores.put("correo", "Escriba un correo válido.");
        }
        try {
            Rol.valueOf(Textos.limpiar(rol));
        } catch (IllegalArgumentException e) {
            errores.put("rol", "Seleccione un rol válido.");
        }
    }
}
