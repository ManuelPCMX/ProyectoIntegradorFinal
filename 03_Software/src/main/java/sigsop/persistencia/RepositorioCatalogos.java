package sigsop.persistencia;

import java.util.List;
import java.util.Optional;
import sigsop.dominio.Equipo;
import sigsop.dominio.Laboratorio;
import sigsop.dominio.TipoFalla;

/** Puerto de persistencia de los catálogos: laboratorios, equipos y tipos de falla. */
public interface RepositorioCatalogos {

    /** @return todos los laboratorios */
    List<Laboratorio> laboratorios();

    /** @return todos los equipos */
    List<Equipo> equipos();

    /** @return todos los tipos de falla */
    List<TipoFalla> tiposDeFalla();

    /**
     * @param id identificador
     * @return el laboratorio, si existe
     */
    Optional<Laboratorio> laboratorio(long id);

    /**
     * @param id identificador
     * @return el equipo, si existe
     */
    Optional<Equipo> equipo(long id);

    /**
     * @param id identificador
     * @return el tipo de falla, si existe
     */
    Optional<TipoFalla> tipoDeFalla(long id);

    /**
     * Inserta o actualiza un laboratorio.
     *
     * @param laboratorio laboratorio
     * @return el laboratorio guardado
     */
    Laboratorio guardar(Laboratorio laboratorio);

    /**
     * Inserta o actualiza un equipo.
     *
     * @param equipo equipo
     * @return el equipo guardado
     */
    Equipo guardar(Equipo equipo);

    /**
     * Inserta o actualiza un tipo de falla.
     *
     * @param tipo tipo de falla
     * @return el tipo guardado
     */
    TipoFalla guardar(TipoFalla tipo);
}
