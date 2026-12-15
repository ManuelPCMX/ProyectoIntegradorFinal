package sigsop.servicios;

import java.util.Arrays;
import sigsop.dominio.AccesoDenegado;
import sigsop.dominio.Rol;
import sigsop.dominio.Usuario;

/** Comprobaciones de autorización por rol que aplican los servicios (defensa en profundidad, RNF-03). */
final class Permisos {

    private Permisos() {
    }

    static void exigirRol(Usuario actor, Rol... roles) {
        if (actor == null || !actor.isActivo() || Arrays.stream(roles).noneMatch(r -> r == actor.getRol())) {
            throw new AccesoDenegado("Acceso denegado: la operación requiere el rol "
                    + String.join(" o ", Arrays.stream(roles).map(Rol::etiqueta).toList()) + ".");
        }
    }

    static void exigirSesion(Usuario actor) {
        if (actor == null || !actor.isActivo()) {
            throw new AccesoDenegado("Acceso denegado: inicie sesión.");
        }
    }
}
