package sigsop.persistencia;

import static sigsop.persistencia.Celdas.aBooleano;
import static sigsop.persistencia.Celdas.aFecha;
import static sigsop.persistencia.Celdas.aLong;
import static sigsop.persistencia.Celdas.booleano;
import static sigsop.persistencia.Celdas.texto;

import java.nio.file.Path;
import sigsop.dominio.Notificacion;

/** Notificaciones persistidas en {@code notificaciones.tsv}. */
public final class RepositorioNotificacionesEnArchivo extends RepositorioNotificacionesEnMemoria {

    private final ArchivoTabular tabla;

    /**
     * Abre la tabla y carga sus filas.
     *
     * @param directorio directorio de datos
     */
    public RepositorioNotificacionesEnArchivo(Path directorio) {
        tabla = new ArchivoTabular(directorio.resolve("notificaciones.tsv"), "id", "usuario_id", "folio", "fecha",
                "asunto", "mensaje", "leida");
        tabla.leer().forEach(f -> super.guardar(new Notificacion(aLong(f[0]), aLong(f[1]), f[2], aFecha(f[3]), f[4],
                f[5], aBooleano(f[6]))));
    }

    @Override
    public synchronized Notificacion guardar(Notificacion notificacion) {
        Notificacion guardada = super.guardar(notificacion);
        tabla.escribir(todas().stream().map(n -> new String[] {
            texto(n.getId()), texto(n.getUsuarioId()), n.getFolio(), texto(n.getFecha()), n.getAsunto(),
            n.getMensaje(), booleano(n.isLeida())}).toList());
        return guardada;
    }
}
