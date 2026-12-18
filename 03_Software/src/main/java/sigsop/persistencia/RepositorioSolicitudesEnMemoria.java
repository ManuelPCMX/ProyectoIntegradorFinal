package sigsop.persistencia;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicLong;
import sigsop.dominio.EventoHistorial;
import sigsop.dominio.Solicitud;
import sigsop.dominio.Vinculacion;

/** Repositorio de solicitudes, historial y vinculaciones en memoria. */
public class RepositorioSolicitudesEnMemoria implements RepositorioSolicitudes {

    private final Map<String, Solicitud> solicitudes = new ConcurrentHashMap<>();
    private final List<EventoHistorial> eventos = new CopyOnWriteArrayList<>();
    private final List<Vinculacion> vinculaciones = new CopyOnWriteArrayList<>();
    private final AtomicLong secuenciaEventos = new AtomicLong();

    @Override
    public Optional<Solicitud> buscar(String folio) {
        return folio == null ? Optional.empty() : Optional.ofNullable(solicitudes.get(folio.trim().toUpperCase()));
    }

    @Override
    public List<Solicitud> listar() {
        List<Solicitud> lista = new ArrayList<>(solicitudes.values());
        lista.sort(Comparator.comparing(Solicitud::getFechaRegistro).thenComparing(Solicitud::getFolio));
        return lista;
    }

    @Override
    public List<Solicitud> abiertas(long laboratorioId, long tipoFallaId) {
        return listar().stream().filter(s -> s.getEstado().estaAbierta() && s.getLaboratorioId() == laboratorioId
                && s.getTipoFallaId() == tipoFallaId).toList();
    }

    @Override
    public void guardar(Solicitud solicitud) {
        solicitudes.put(solicitud.getFolio(), solicitud);
    }

    @Override
    public synchronized String siguienteFolio(int anio) {
        String prefijo = "SOL-" + anio + "-";
        int mayor = solicitudes.keySet().stream()
                .filter(f -> f.startsWith(prefijo))
                .mapToInt(f -> Integer.parseInt(f.substring(prefijo.length())))
                .max().orElse(0);
        return prefijo + String.format("%04d", mayor + 1);
    }

    @Override
    public EventoHistorial agregarEvento(EventoHistorial evento) {
        EventoHistorial conId = evento.id() == 0 ? evento.conId(secuenciaEventos.incrementAndGet()) : evento;
        secuenciaEventos.accumulateAndGet(conId.id(), Math::max);
        eventos.add(conId);
        return conId;
    }

    @Override
    public List<EventoHistorial> historial(String folio) {
        return eventos.stream().filter(e -> e.folio().equals(folio))
                .sorted(Comparator.comparing(EventoHistorial::fecha).thenComparingLong(EventoHistorial::id))
                .toList();
    }

    @Override
    public void agregarVinculacion(Vinculacion vinculacion) {
        vinculaciones.add(vinculacion);
    }

    @Override
    public List<Vinculacion> vinculaciones(String folio) {
        return vinculaciones.stream().filter(v -> v.folio().equals(folio)).toList();
    }

    @Override
    public List<Vinculacion> vinculacionesDeUsuario(long usuarioId) {
        return vinculaciones.stream().filter(v -> v.usuarioId() == usuarioId).toList();
    }
}
