package sigsop.persistencia;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import sigsop.dominio.Equipo;
import sigsop.dominio.Laboratorio;
import sigsop.dominio.TipoFalla;

/** Repositorio de catálogos en memoria. */
public class RepositorioCatalogosEnMemoria implements RepositorioCatalogos {

    private final Map<Long, Laboratorio> laboratorios = new ConcurrentHashMap<>();
    private final Map<Long, Equipo> equipos = new ConcurrentHashMap<>();
    private final Map<Long, TipoFalla> tipos = new ConcurrentHashMap<>();
    private final AtomicLong secuenciaLaboratorios = new AtomicLong();
    private final AtomicLong secuenciaEquipos = new AtomicLong();
    private final AtomicLong secuenciaTipos = new AtomicLong();

    @Override
    public List<Laboratorio> laboratorios() {
        List<Laboratorio> lista = new ArrayList<>(laboratorios.values());
        lista.sort(Comparator.comparingLong(Laboratorio::getId));
        return lista;
    }

    @Override
    public List<Equipo> equipos() {
        List<Equipo> lista = new ArrayList<>(equipos.values());
        lista.sort(Comparator.comparingLong(Equipo::getId));
        return lista;
    }

    @Override
    public List<TipoFalla> tiposDeFalla() {
        List<TipoFalla> lista = new ArrayList<>(tipos.values());
        lista.sort(Comparator.comparingLong(TipoFalla::getId));
        return lista;
    }

    @Override
    public Optional<Laboratorio> laboratorio(long id) {
        return Optional.ofNullable(laboratorios.get(id));
    }

    @Override
    public Optional<Equipo> equipo(long id) {
        return Optional.ofNullable(equipos.get(id));
    }

    @Override
    public Optional<TipoFalla> tipoDeFalla(long id) {
        return Optional.ofNullable(tipos.get(id));
    }

    @Override
    public synchronized Laboratorio guardar(Laboratorio laboratorio) {
        laboratorio.setId(asignarId(laboratorio.getId(), secuenciaLaboratorios));
        laboratorios.put(laboratorio.getId(), laboratorio);
        return laboratorio;
    }

    @Override
    public synchronized Equipo guardar(Equipo equipo) {
        equipo.setId(asignarId(equipo.getId(), secuenciaEquipos));
        equipos.put(equipo.getId(), equipo);
        return equipo;
    }

    @Override
    public synchronized TipoFalla guardar(TipoFalla tipo) {
        tipo.setId(asignarId(tipo.getId(), secuenciaTipos));
        tipos.put(tipo.getId(), tipo);
        return tipo;
    }

    private static long asignarId(long id, AtomicLong secuencia) {
        if (id == 0) {
            return secuencia.incrementAndGet();
        }
        secuencia.accumulateAndGet(id, Math::max);
        return id;
    }
}
