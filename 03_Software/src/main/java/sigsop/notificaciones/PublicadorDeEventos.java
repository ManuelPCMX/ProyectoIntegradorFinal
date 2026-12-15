package sigsop.notificaciones;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Sujeto del patrón Observer: el servicio de solicitudes publica los hechos sin
 * conocer quién los consume (notificación en la aplicación, buzón de correo...).
 * Un oyente que falla no interrumpe la operación del usuario ni a los demás oyentes.
 */
public final class PublicadorDeEventos {

    private static final Logger REGISTRO = Logger.getLogger(PublicadorDeEventos.class.getName());

    private final List<OyenteDeSolicitudes> oyentes = new CopyOnWriteArrayList<>();

    /**
     * Suscribe un oyente.
     *
     * @param oyente oyente a suscribir
     */
    public void suscribir(OyenteDeSolicitudes oyente) {
        oyentes.add(oyente);
    }

    /**
     * Notifica un hecho a todos los oyentes.
     *
     * @param evento hecho ocurrido
     */
    public void publicar(EventoDeSolicitud evento) {
        for (OyenteDeSolicitudes oyente : oyentes) {
            try {
                oyente.alOcurrir(evento);
            } catch (RuntimeException e) {
                REGISTRO.log(Level.WARNING, "Un oyente falló al procesar " + evento.tipo() + " de "
                        + evento.solicitud().getFolio(), e);
            }
        }
    }
}
