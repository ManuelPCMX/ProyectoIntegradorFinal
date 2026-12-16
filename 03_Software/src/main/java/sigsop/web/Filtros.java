package sigsop.web;

import java.security.MessageDigest;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import sigsop.dominio.AccesoDenegado;
import sigsop.dominio.Rol;

/**
 * Filtros de seguridad implementados como decoradores de {@link Manejador}
 * (patrón Decorator): cada uno agrega una comprobación y delega en el manejador
 * envuelto. Se combinan al registrar las rutas, por ejemplo
 * {@code conRol(conCsrf(manejador), Rol.COORDINADOR)}.
 */
public final class Filtros {

    private Filtros() {
    }

    /**
     * Exige un usuario autenticado; si no lo hay, redirige al inicio de sesión.
     *
     * @param siguiente manejador envuelto
     * @return manejador decorado
     */
    public static Manejador autenticado(Manejador siguiente) {
        return peticion -> {
            if (peticion.usuario() == null) {
                if ("GET".equals(peticion.metodo())) {
                    return Respuesta.redirigir("/login?destino=" + java.net.URLEncoder.encode(peticion.ruta(),
                            StandardCharsets.UTF_8));
                }
                throw new AccesoDenegado("Acceso denegado: su sesión no existe o expiró. Inicie sesión de nuevo.");
            }
            return siguiente.manejar(peticion);
        };
    }

    /**
     * Exige uno de los roles indicados (además de la autenticación).
     *
     * @param siguiente manejador envuelto
     * @param roles     roles permitidos
     * @return manejador decorado
     */
    public static Manejador conRol(Manejador siguiente, Rol... roles) {
        return autenticado(peticion -> {
            if (Arrays.stream(roles).noneMatch(r -> r == peticion.usuario().getRol())) {
                throw new AccesoDenegado("Acceso denegado: esta función es solo para el rol "
                        + String.join(" o ", Arrays.stream(roles).map(Rol::etiqueta).toList()) + ".");
            }
            return siguiente.manejar(peticion);
        });
    }

    /**
     * Exige el token CSRF de la sesión en los formularios enviados (POST).
     *
     * @param siguiente manejador envuelto
     * @return manejador decorado
     */
    public static Manejador conCsrf(Manejador siguiente) {
        return peticion -> {
            Sesion sesion = peticion.sesion();
            String enviado = peticion.campo("_csrf");
            if (sesion == null || enviado == null || !MessageDigest.isEqual(
                    sesion.tokenCsrf().getBytes(StandardCharsets.UTF_8), enviado.getBytes(StandardCharsets.UTF_8))) {
                throw new AccesoDenegado("Acceso denegado: el formulario caducó o no es válido (CSRF). Recargue la página.");
            }
            return siguiente.manejar(peticion);
        };
    }
}
