package sigsop.pruebas;

import static sigsop.pruebas.Verificador.sonIguales;

import java.util.List;
import sigsop.dominio.EstadoSolicitud;
import sigsop.dominio.EventoHistorial;
import sigsop.dominio.Prioridad;
import sigsop.dominio.Solicitud;

/**
 * Prueba de caracterización del ciclo de vida de una solicitud (SRS, máquina de
 * estados): ejecuta cada operación en cada estado y compara el resultado, el evento
 * del historial y el mensaje con la matriz completa. Se escribió antes de
 * refactorizar al patrón State (T-03) y se usa como prueba de regresión.
 */
final class PruebasDeCicloDeVida {

    private static final String NO_ASIGNAR = "OperacionNoPermitida: No se puede asignar una solicitud cerrada.";
    private static final String NO_COMENTAR = "OperacionNoPermitida: La solicitud está cerrada; no admite comentarios.";
    private static final String SIN_TECNICO = "AccesoDenegado: Acceso denegado: la solicitud no está asignada a usted.";

    private PruebasDeCicloDeVida() {
    }

    /** Operación del servicio que se aplica a una solicitud. */
    @FunctionalInterface
    private interface Operacion {
        void aplicar(Escenario e, String folio);
    }

    static void ejecutar(Verificador v) {
        v.grupo("Ciclo de vida de la solicitud (matriz de estados)", "Regresión");
        v.prueba("CP-43", "Matriz completa de 5 estados por 8 operaciones: resultado, historial y mensajes (regresión de State, T-03)", () -> {
            Operacion asignar = (e, f) -> e.solicitudes.asignar(e.coordinador, f, e.tecnico1.getId(), Prioridad.BAJA);
            Operacion comentar = (e, f) -> e.solicitudes.comentar(e.coordinador, f, "Avance de la atención.");
            Operacion cerrar = (e, f) -> e.solicitudes.cerrar(e.coordinador, f, "Se reemplazó la fuente de poder.");

            verificar("asignar", asignar, List.of("ASIGNADA por ASIGNACION", "ASIGNADA por REASIGNACION",
                    "EN_ATENCION por REASIGNACION", "EN_ESPERA por REASIGNACION", NO_ASIGNAR));
            verificar("comentar", comentar, List.of("REGISTRADA por COMENTARIO", "ASIGNADA por COMENTARIO",
                    "EN_ATENCION por COMENTARIO", "EN_ESPERA por COMENTARIO", NO_COMENTAR));
            verificar("cerrar", cerrar, List.of("OperacionNoPermitida: Asigne la solicitud antes de cerrarla.",
                    "CERRADA por CIERRE", "CERRADA por CIERRE", "CERRADA por CIERRE",
                    "OperacionNoPermitida: La solicitud ya está cerrada."));

            for (EstadoSolicitud destino : EstadoSolicitud.values()) {
                verificar("cambiar a " + destino, (e, f) -> e.solicitudes.cambiarEstado(e.tecnico1, f, destino, null), List.of(
                        SIN_TECNICO,
                        destino == EstadoSolicitud.EN_ATENCION ? "EN_ATENCION por CAMBIO_ESTADO" : noPasa("Asignada", destino),
                        destino == EstadoSolicitud.EN_ESPERA ? "EN_ESPERA por CAMBIO_ESTADO" : noPasa("En atención", destino),
                        destino == EstadoSolicitud.EN_ATENCION ? "EN_ATENCION por CAMBIO_ESTADO" : noPasa("En espera", destino),
                        noPasa("Cerrada", destino)));
            }
        });
    }

    /** Aplica la operación en los cinco estados (en el orden del enum) y compara con lo esperado. */
    private static void verificar(String nombre, Operacion operacion, List<String> esperados) {
        for (EstadoSolicitud inicial : EstadoSolicitud.values()) {
            Escenario e = new Escenario();
            Solicitud s = enEstado(e, inicial);
            String folio = s.getFolio();
            int eventosAntes = e.repoSolicitudes.historial(folio).size();
            String obtenido;
            try {
                operacion.aplicar(e, folio);
                List<EventoHistorial> h = e.repoSolicitudes.historial(folio);
                EventoHistorial ultimo = h.get(h.size() - 1);
                sonIguales(eventosAntes + 1, h.size(), nombre + " en " + inicial + " agrega un evento");
                sonIguales(inicial, ultimo.estadoAnterior(), nombre + " en " + inicial + ": estado anterior del evento");
                sonIguales(s.getEstado(), ultimo.estadoNuevo(), nombre + " en " + inicial + ": estado nuevo del evento");
                obtenido = s.getEstado() + " por " + ultimo.tipo();
            } catch (RuntimeException ex) {
                sonIguales(inicial, s.getEstado(), nombre + " rechazada en " + inicial + " no cambia el estado");
                sonIguales(eventosAntes, e.repoSolicitudes.historial(folio).size(), nombre + " rechazada no deja historial");
                obtenido = ex.getClass().getSimpleName() + ": " + ex.getMessage();
            }
            sonIguales(esperados.get(inicial.ordinal()), obtenido, nombre + " en " + inicial);
        }
    }

    private static Solicitud enEstado(Escenario e, EstadoSolicitud estado) {
        Solicitud s = e.registrar(e.datosValidos());
        String f = s.getFolio();
        if (estado != EstadoSolicitud.REGISTRADA) {
            e.solicitudes.asignar(e.coordinador, f, e.tecnico1.getId(), Prioridad.MEDIA);
        }
        if (estado == EstadoSolicitud.EN_ATENCION || estado == EstadoSolicitud.EN_ESPERA) {
            e.solicitudes.cambiarEstado(e.tecnico1, f, EstadoSolicitud.EN_ATENCION, null);
        }
        if (estado == EstadoSolicitud.EN_ESPERA) {
            e.solicitudes.cambiarEstado(e.tecnico1, f, EstadoSolicitud.EN_ESPERA, null);
        }
        if (estado == EstadoSolicitud.CERRADA) {
            e.solicitudes.cerrar(e.tecnico1, f, "Se reinstaló el sistema operativo.");
        }
        return s;
    }

    private static String noPasa(String desde, EstadoSolicitud destino) {
        return "OperacionNoPermitida: No se puede pasar de «" + desde + "» a «" + destino.etiqueta() + "».";
    }
}
