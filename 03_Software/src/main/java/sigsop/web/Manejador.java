package sigsop.web;

/**
 * Componente que atiende una petición. Los filtros de seguridad son decoradores
 * que implementan esta misma interfaz y envuelven a otro manejador (patrón Decorator).
 */
@FunctionalInterface
public interface Manejador {

    /**
     * Atiende la petición.
     *
     * @param peticion petición
     * @return respuesta
     * @throws Exception errores que el servidor traduce a páginas de error
     */
    Respuesta manejar(Peticion peticion) throws Exception;
}
