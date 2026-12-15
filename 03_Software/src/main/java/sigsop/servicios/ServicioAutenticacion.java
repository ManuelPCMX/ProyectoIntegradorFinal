package sigsop.servicios;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.Optional;
import sigsop.dominio.ErrorDeValidacion;
import sigsop.dominio.OperacionNoPermitida;
import sigsop.dominio.Usuario;
import sigsop.persistencia.RepositorioUsuarios;

/**
 * Autenticación de usuarios (RF-10, RNF-03): verifica la contraseña con PBKDF2,
 * rechaza cuentas dadas de baja y bloquea temporalmente la cuenta tras varios
 * intentos fallidos consecutivos.
 */
public final class ServicioAutenticacion {

    /** Mensaje genérico: no revela si el usuario existe. */
    public static final String CREDENCIALES_INVALIDAS = "Usuario o contraseña incorrectos.";

    private final RepositorioUsuarios usuarios;
    private final CifradorDeContrasenas cifrador;
    private final Clock reloj;
    private final int intentosMaximos;
    private final int minutosDeBloqueo;
    private final String hashFicticio;

    /**
     * Crea el servicio.
     *
     * @param usuarios         repositorio de usuarios
     * @param cifrador         cifrador de contraseñas
     * @param reloj            reloj del sistema
     * @param intentosMaximos  intentos fallidos antes de bloquear (p. ej. 5)
     * @param minutosDeBloqueo duración del bloqueo (p. ej. 15)
     */
    public ServicioAutenticacion(RepositorioUsuarios usuarios, CifradorDeContrasenas cifrador, Clock reloj,
                                 int intentosMaximos, int minutosDeBloqueo) {
        this.usuarios = usuarios;
        this.cifrador = cifrador;
        this.reloj = reloj;
        this.intentosMaximos = intentosMaximos;
        this.minutosDeBloqueo = minutosDeBloqueo;
        this.hashFicticio = cifrador.cifrar("contrasena-de-referencia-1");
    }

    /**
     * Autentica a un usuario.
     *
     * @param nombreUsuario nombre de usuario
     * @param contrasena    contraseña en claro
     * @return el usuario autenticado
     * @throws OperacionNoPermitida si las credenciales son inválidas, la cuenta está inactiva o bloqueada
     */
    public synchronized Usuario autenticar(String nombreUsuario, String contrasena) {
        Optional<Usuario> encontrado = usuarios.buscarPorNombreUsuario(Textos.limpiar(nombreUsuario));
        if (encontrado.isEmpty()) {
            // Se calcula un hash de todos modos para no revelar por tiempo de respuesta si el usuario existe.
            cifrador.verificar(contrasena == null ? "" : contrasena, hashFicticio);
            throw new OperacionNoPermitida(CREDENCIALES_INVALIDAS);
        }
        Usuario usuario = encontrado.get();
        LocalDateTime ahora = LocalDateTime.now(reloj);
        if (usuario.estaBloqueado(ahora)) {
            throw new OperacionNoPermitida("Cuenta bloqueada temporalmente por intentos fallidos. Intente de nuevo después de las "
                    + usuario.getBloqueadoHasta().toLocalTime().withNano(0) + ".");
        }
        if (!cifrador.verificar(contrasena, usuario.getHashContrasena())) {
            registrarFallo(usuario, ahora);
            throw new OperacionNoPermitida(CREDENCIALES_INVALIDAS);
        }
        if (!usuario.isActivo()) {
            throw new OperacionNoPermitida("La cuenta está dada de baja. Contacte al administrador.");
        }
        if (usuario.getIntentosFallidos() > 0 || usuario.getBloqueadoHasta() != null) {
            usuario.setIntentosFallidos(0);
            usuario.setBloqueadoHasta(null);
            usuarios.guardar(usuario);
        }
        return usuario;
    }

    /**
     * Cambia la contraseña del propio usuario.
     *
     * @param usuario  usuario autenticado
     * @param actual   contraseña actual
     * @param nueva    contraseña nueva
     * @param confirma confirmación de la nueva
     */
    public synchronized void cambiarContrasena(Usuario usuario, String actual, String nueva, String confirma) {
        if (!cifrador.verificar(actual, usuario.getHashContrasena())) {
            throw ErrorDeValidacion.de("actual", "La contraseña actual no es correcta.");
        }
        validarPolitica(nueva);
        if (!nueva.equals(confirma)) {
            throw ErrorDeValidacion.de("confirmacion", "La confirmación no coincide con la contraseña nueva.");
        }
        usuario.setHashContrasena(cifrador.cifrar(nueva));
        usuarios.guardar(usuario);
    }

    /**
     * Política mínima de contraseñas: 8 a 64 caracteres con al menos una letra y un dígito.
     *
     * @param contrasena contraseña propuesta
     */
    public static void validarPolitica(String contrasena) {
        if (contrasena == null || contrasena.length() < 8 || contrasena.length() > 64
                || !contrasena.matches(".*\\p{L}.*") || !contrasena.matches(".*\\d.*")) {
            throw ErrorDeValidacion.de("nueva", "La contraseña debe tener de 8 a 64 caracteres, con letras y números.");
        }
    }

    private void registrarFallo(Usuario usuario, LocalDateTime ahora) {
        int intentos = usuario.getIntentosFallidos() + 1;
        usuario.setIntentosFallidos(intentos);
        if (intentos >= intentosMaximos) {
            usuario.setBloqueadoHasta(ahora.plusMinutes(minutosDeBloqueo));
            usuario.setIntentosFallidos(0);
        }
        usuarios.guardar(usuario);
    }
}
