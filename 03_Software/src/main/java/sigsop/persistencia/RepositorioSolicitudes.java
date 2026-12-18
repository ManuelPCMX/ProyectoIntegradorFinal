package sigsop.persistencia;

import java.util.List;
import java.util.Optional;
import sigsop.dominio.EventoHistorial;
import sigsop.dominio.Solicitud;
import sigsop.dominio.Vinculacion;

/** Puerto de persistencia de solicitudes, su historial y sus vinculaciones. */
public interface RepositorioSolicitudes {

    /**
     * @param folio folio
     * @return la solicitud, si existe
     */
    Optional<Solicitud> buscar(String folio);

    /** @return todas las solicitudes */
    List<Solicitud> listar();

    /**
     * @param laboratorioId laboratorio
     * @param tipoFallaId   tipo de falla
     * @return solicitudes sin cerrar de ese laboratorio y tipo de falla
     */
    List<Solicitud> abiertas(long laboratorioId, long tipoFallaId);

    /**
     * Inserta o actualiza una solicitud.
     *
     * @param solicitud solicitud
     */
    void guardar(Solicitud solicitud);

    /**
     * Genera el siguiente folio del año: {@code SOL-AAAA-NNNN}.
     *
     * @param anio año de registro
     * @return folio no usado
     */
    String siguienteFolio(int anio);

    /**
     * Agrega un evento al historial (solo inserción).
     *
     * @param evento evento sin id
     * @return evento con id asignado
     */
    EventoHistorial agregarEvento(EventoHistorial evento);

    /**
     * @param folio folio
     * @return historial de la solicitud en orden cronológico
     */
    List<EventoHistorial> historial(String folio);

    /**
     * Registra que un usuario se vinculó a una solicitud.
     *
     * @param vinculacion vinculación
     */
    void agregarVinculacion(Vinculacion vinculacion);

    /**
     * @param folio folio
     * @return vinculaciones de la solicitud
     */
    List<Vinculacion> vinculaciones(String folio);

    /**
     * @param usuarioId usuario
     * @return vinculaciones del usuario
     */
    List<Vinculacion> vinculacionesDeUsuario(long usuarioId);
}
