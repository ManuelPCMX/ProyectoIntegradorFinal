package sigsop.web;

import java.security.SecureRandom;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Crea, valida y expira sesiones (RNF-03). Los identificadores tienen 256 bits
 * aleatorios; al iniciar sesión se emite un identificador nuevo (evita la fijación
 * de sesión) y las sesiones expiran tras un periodo de inactividad.
 */
public final class GestorDeSesiones {

    /** Nombre de la cookie de sesión. */
    public static final String COOKIE = "SIGSOP_SESION";

    private final Map<String, Sesion> sesiones = new ConcurrentHashMap<>();
    private final SecureRandom aleatorio = new SecureRandom();
    private final Duration inactividad;
    private final Clock reloj;

    /**
     * Crea el gestor.
     *
     * @param minutosInactividad minutos sin actividad antes de expirar
     * @param reloj              reloj
     */
    public GestorDeSesiones(int minutosInactividad, Clock reloj) {
        this.inactividad = Duration.ofMinutes(minutosInactividad);
        this.reloj = reloj;
    }

    /**
     * Busca una sesión vigente y renueva su último acceso.
     *
     * @param id identificador recibido en la cookie
     * @return la sesión o {@code null} si no existe o expiró
     */
    public Sesion buscar(String id) {
        if (id == null) {
            return null;
        }
        Sesion s = sesiones.get(id);
        if (s == null) {
            return null;
        }
        Instant ahora = reloj.instant();
        if (s.ultimoAcceso().plus(inactividad).isBefore(ahora)) {
            sesiones.remove(id);
            return null;
        }
        s.tocar(ahora);
        return s;
    }

    /**
     * Crea una sesión anónima (para el formulario de inicio de sesión).
     *
     * @return sesión nueva
     */
    public Sesion crearAnonima() {
        return registrar(null);
    }

    /**
     * Crea una sesión autenticada y destruye la anterior.
     *
     * @param anterior  sesión anónima previa (puede ser {@code null})
     * @param usuarioId usuario autenticado
     * @return sesión nueva con identificador distinto
     */
    public Sesion autenticar(Sesion anterior, long usuarioId) {
        if (anterior != null) {
            sesiones.remove(anterior.id());
        }
        return registrar(usuarioId);
    }

    /**
     * Cierra una sesión.
     *
     * @param sesion sesión a eliminar
     */
    public void cerrar(Sesion sesion) {
        if (sesion != null) {
            sesiones.remove(sesion.id());
        }
    }

    /**
     * Cierra las sesiones de un usuario, salvo la indicada. Se usa al cambiar o restablecer
     * la contraseña para expulsar a quien hubiera entrado con la anterior.
     *
     * @param usuarioId usuario cuyas sesiones se cierran
     * @param excepto   sesión que se conserva (puede ser {@code null})
     */
    public void cerrarDeUsuario(long usuarioId, Sesion excepto) {
        sesiones.values().removeIf(s -> s != excepto && s.usuarioId() != null && s.usuarioId() == usuarioId);
    }

    /** Elimina las sesiones expiradas (se invoca periódicamente). */
    public void depurar() {
        Instant limite = reloj.instant().minus(inactividad);
        sesiones.values().removeIf(s -> s.ultimoAcceso().isBefore(limite));
    }

    /** @return sesiones activas */
    public int activas() {
        return sesiones.size();
    }

    private Sesion registrar(Long usuarioId) {
        Sesion s = new Sesion(token(), token(), usuarioId, reloj.instant());
        sesiones.put(s.id(), s);
        return s;
    }

    private String token() {
        byte[] bytes = new byte[32];
        aleatorio.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }
}
