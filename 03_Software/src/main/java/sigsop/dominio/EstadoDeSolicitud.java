package sigsop.dominio;

import java.time.LocalDateTime;
import java.util.Set;

/**
 * Comportamiento de una {@link Solicitud} en cada etapa de su ciclo de vida (patrón
 * State). {@code Solicitud} es el contexto y delega aquí; cada subclase decide qué
 * operaciones admite, cómo modifican la solicitud y a qué estado llevan.
 *
 * <p>Lo que una clase no redefine se rechaza con {@link OperacionNoPermitida}, de modo
 * que un estado nuevo es restrictivo mientras no declare lo contrario. La jerarquía
 * es sellada: todos los estados están en este archivo.</p>
 */
public abstract sealed class EstadoDeSolicitud {

    private EstadoDeSolicitud() {
    }

    /**
     * Estados a los que el técnico asignado puede llevar la solicitud (RF-04).
     *
     * @return destinos permitidos; vacío si no puede cambiarla
     */
    public Set<EstadoSolicitud> destinosDelTecnico() {
        return Set.of();
    }

    /**
     * Indica si la solicitud admite asignaciones y comentarios.
     *
     * @return {@code false} solo cuando está cerrada
     */
    public boolean admiteCambios() {
        return true;
    }

    /**
     * Indica si la solicitud se puede cerrar desde este estado.
     *
     * @return {@code true} si ya tiene un técnico responsable y sigue abierta
     */
    public boolean admiteCierre() {
        return false;
    }

    /**
     * Asigna o reasigna el técnico y la prioridad.
     *
     * @param s         solicitud
     * @param tecnicoId técnico responsable
     * @param prioridad prioridad ya validada
     * @param momento   fecha y hora
     * @return tipo de evento ocurrido: asignación o reasignación
     */
    abstract TipoEvento asignar(Solicitud s, long tecnicoId, Prioridad prioridad, LocalDateTime momento);

    /**
     * Cambia el estado por decisión del técnico.
     *
     * @param s       solicitud
     * @param destino estado destino
     */
    final void cambiarA(Solicitud s, EstadoSolicitud destino) {
        if (destino == null || !destinosDelTecnico().contains(destino)) {
            throw new OperacionNoPermitida("No se puede pasar de «" + s.getEstado().etiqueta() + "» a «"
                    + (destino == null ? "?" : destino.etiqueta()) + "».");
        }
        s.setEstado(destino);
    }

    /** Comprueba que se admiten comentarios. */
    void exigirComentable() {
    }

    /**
     * Cierra la solicitud con su solución (RN-04).
     *
     * @param s         solicitud
     * @param solucion  solución aplicada
     * @param cerradaPor usuario que cierra
     * @param momento   fecha y hora
     */
    abstract void cerrar(Solicitud s, String solucion, long cerradaPor, LocalDateTime momento);

    /** Pendiente de asignación: solo se puede asignar o comentar. */
    static final class Registrada extends EstadoDeSolicitud {
        @Override
        TipoEvento asignar(Solicitud s, long tecnicoId, Prioridad prioridad, LocalDateTime momento) {
            s.setTecnicoId(tecnicoId);
            s.setPrioridad(prioridad);
            s.setFechaAsignacion(momento);
            s.setEstado(EstadoSolicitud.ASIGNADA);
            return TipoEvento.ASIGNACION;
        }

        @Override
        void cerrar(Solicitud s, String solucion, long cerradaPor, LocalDateTime momento) {
            throw new OperacionNoPermitida("Asigne la solicitud antes de cerrarla.");
        }
    }

    /** Comportamiento común de las etapas con técnico responsable. */
    private abstract static sealed class ConTecnico extends EstadoDeSolicitud {
        @Override
        public boolean admiteCierre() {
            return true;
        }

        @Override
        TipoEvento asignar(Solicitud s, long tecnicoId, Prioridad prioridad, LocalDateTime momento) {
            s.setTecnicoId(tecnicoId);
            s.setPrioridad(prioridad);
            return TipoEvento.REASIGNACION;
        }

        @Override
        void cerrar(Solicitud s, String solucion, long cerradaPor, LocalDateTime momento) {
            s.setSolucion(solucion);
            s.setFechaCierre(momento);
            s.setCerradaPorId(cerradaPor);
            s.setEstado(EstadoSolicitud.CERRADA);
        }
    }

    /** Asignada, aún sin iniciar. */
    static final class Asignada extends ConTecnico {
        @Override
        public Set<EstadoSolicitud> destinosDelTecnico() {
            return Set.of(EstadoSolicitud.EN_ATENCION);
        }
    }

    /** El técnico trabaja en la falla. */
    static final class EnAtencion extends ConTecnico {
        @Override
        public Set<EstadoSolicitud> destinosDelTecnico() {
            return Set.of(EstadoSolicitud.EN_ESPERA);
        }
    }

    /** Atención detenida temporalmente. */
    static final class EnEspera extends ConTecnico {
        @Override
        public Set<EstadoSolicitud> destinosDelTecnico() {
            return Set.of(EstadoSolicitud.EN_ATENCION);
        }
    }

    /** Etapa final: no admite más operaciones. */
    static final class Cerrada extends EstadoDeSolicitud {
        @Override
        public boolean admiteCambios() {
            return false;
        }

        @Override
        TipoEvento asignar(Solicitud s, long tecnicoId, Prioridad prioridad, LocalDateTime momento) {
            throw new OperacionNoPermitida("No se puede asignar una solicitud cerrada.");
        }

        @Override
        void exigirComentable() {
            throw new OperacionNoPermitida("La solicitud está cerrada; no admite comentarios.");
        }

        @Override
        void cerrar(Solicitud s, String solucion, long cerradaPor, LocalDateTime momento) {
            throw new OperacionNoPermitida("La solicitud ya está cerrada.");
        }
    }
}
