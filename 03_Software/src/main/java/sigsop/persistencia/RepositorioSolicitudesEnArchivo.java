package sigsop.persistencia;

import static sigsop.persistencia.Celdas.aBooleano;
import static sigsop.persistencia.Celdas.aEnum;
import static sigsop.persistencia.Celdas.aFecha;
import static sigsop.persistencia.Celdas.aLong;
import static sigsop.persistencia.Celdas.aLongOpcional;
import static sigsop.persistencia.Celdas.booleano;
import static sigsop.persistencia.Celdas.texto;

import java.nio.file.Path;
import sigsop.dominio.EstadoSolicitud;
import sigsop.dominio.EventoHistorial;
import sigsop.dominio.Prioridad;
import sigsop.dominio.Solicitud;
import sigsop.dominio.TipoEvento;
import sigsop.dominio.Vinculacion;

/**
 * Solicitudes persistidas en {@code solicitudes.tsv} (reescritura atómica), con
 * historial en {@code historial.tsv} y vinculaciones en {@code vinculaciones.tsv}
 * (tablas de solo inserción).
 */
public final class RepositorioSolicitudesEnArchivo extends RepositorioSolicitudesEnMemoria {

    private final ArchivoTabular tablaSolicitudes;
    private final ArchivoTabular tablaHistorial;
    private final ArchivoTabular tablaVinculaciones;

    /**
     * Abre las tablas y carga sus filas.
     *
     * @param directorio directorio de datos
     */
    public RepositorioSolicitudesEnArchivo(Path directorio) {
        tablaSolicitudes = new ArchivoTabular(directorio.resolve("solicitudes.tsv"), "folio", "solicitante_id",
                "laboratorio_id", "equipo_id", "tipo_falla_id", "descripcion", "afecta_servicio", "prioridad", "estado",
                "tecnico_id", "fecha_registro", "fecha_asignacion", "fecha_cierre", "solucion", "cerrada_por_id");
        tablaHistorial = new ArchivoTabular(directorio.resolve("historial.tsv"), "id", "folio", "fecha", "autor_id",
                "tipo", "estado_anterior", "estado_nuevo", "detalle");
        tablaVinculaciones = new ArchivoTabular(directorio.resolve("vinculaciones.tsv"), "folio", "usuario_id", "fecha");

        for (String[] f : tablaSolicitudes.leer()) {
            Solicitud s = new Solicitud(f[0], aLong(f[1]), aLong(f[2]), aLongOpcional(f[3]), aLong(f[4]), f[5],
                    aBooleano(f[6]), aFecha(f[10]));
            s.setPrioridad(aEnum(Prioridad.class, f[7]));
            s.setEstado(aEnum(EstadoSolicitud.class, f[8]));
            s.setTecnicoId(aLongOpcional(f[9]));
            s.setFechaAsignacion(aFecha(f[11]));
            s.setFechaCierre(aFecha(f[12]));
            s.setSolucion(f[13]);
            s.setCerradaPorId(aLongOpcional(f[14]));
            super.guardar(s);
        }
        for (String[] f : tablaHistorial.leer()) {
            super.agregarEvento(new EventoHistorial(aLong(f[0]), f[1], aFecha(f[2]), aLong(f[3]),
                    aEnum(TipoEvento.class, f[4]), aEnum(EstadoSolicitud.class, f[5]),
                    aEnum(EstadoSolicitud.class, f[6]), f[7]));
        }
        for (String[] f : tablaVinculaciones.leer()) {
            super.agregarVinculacion(new Vinculacion(f[0], aLong(f[1]), aFecha(f[2])));
        }
    }

    @Override
    public synchronized void guardar(Solicitud solicitud) {
        super.guardar(solicitud);
        tablaSolicitudes.escribir(listar().stream().map(s -> new String[] {
            s.getFolio(), texto(s.getSolicitanteId()), texto(s.getLaboratorioId()), texto(s.getEquipoId()),
            texto(s.getTipoFallaId()), s.getDescripcion(), booleano(s.isAfectaServicio()), texto(s.getPrioridad()),
            s.getEstado().name(), texto(s.getTecnicoId()), texto(s.getFechaRegistro()), texto(s.getFechaAsignacion()),
            texto(s.getFechaCierre()), s.getSolucion(), texto(s.getCerradaPorId())
        }).toList());
    }

    @Override
    public synchronized EventoHistorial agregarEvento(EventoHistorial evento) {
        EventoHistorial guardado = super.agregarEvento(evento);
        tablaHistorial.agregar(new String[] {
            texto(guardado.id()), guardado.folio(), texto(guardado.fecha()), texto(guardado.autorId()),
            guardado.tipo().name(), texto(guardado.estadoAnterior()), texto(guardado.estadoNuevo()), guardado.detalle()
        });
        return guardado;
    }

    @Override
    public synchronized void agregarVinculacion(Vinculacion vinculacion) {
        super.agregarVinculacion(vinculacion);
        tablaVinculaciones.agregar(new String[] {
            vinculacion.folio(), texto(vinculacion.usuarioId()), texto(vinculacion.fecha())});
    }
}
