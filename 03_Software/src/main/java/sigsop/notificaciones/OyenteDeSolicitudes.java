package sigsop.notificaciones;

/** Observador de los hechos de las solicitudes (patrón Observer). */
@FunctionalInterface
public interface OyenteDeSolicitudes {

    /**
     * Reacciona a un hecho.
     *
     * @param evento hecho ocurrido
     */
    void alOcurrir(EventoDeSolicitud evento);
}
