package sigsop.persistencia;

import static sigsop.persistencia.Celdas.aBooleano;
import static sigsop.persistencia.Celdas.aLong;
import static sigsop.persistencia.Celdas.booleano;
import static sigsop.persistencia.Celdas.texto;

import java.nio.file.Path;
import sigsop.dominio.Equipo;
import sigsop.dominio.Laboratorio;
import sigsop.dominio.TipoFalla;

/**
 * Catálogos persistidos en {@code laboratorios.tsv}, {@code equipos.tsv} y
 * {@code tipos_falla.tsv}.
 */
public final class RepositorioCatalogosEnArchivo extends RepositorioCatalogosEnMemoria {

    private final ArchivoTabular tablaLaboratorios;
    private final ArchivoTabular tablaEquipos;
    private final ArchivoTabular tablaTipos;

    /**
     * Abre las tablas y carga sus filas.
     *
     * @param directorio directorio de datos
     */
    public RepositorioCatalogosEnArchivo(Path directorio) {
        tablaLaboratorios = new ArchivoTabular(directorio.resolve("laboratorios.tsv"), "id", "nombre", "ubicacion", "activo");
        tablaEquipos = new ArchivoTabular(directorio.resolve("equipos.tsv"), "id", "laboratorio_id", "codigo",
                "descripcion", "activo");
        tablaTipos = new ArchivoTabular(directorio.resolve("tipos_falla.tsv"), "id", "nombre", "activo");
        tablaLaboratorios.leer().forEach(f -> super.guardar(new Laboratorio(aLong(f[0]), f[1], f[2], aBooleano(f[3]))));
        tablaEquipos.leer().forEach(f -> super.guardar(new Equipo(aLong(f[0]), aLong(f[1]), f[2], f[3], aBooleano(f[4]))));
        tablaTipos.leer().forEach(f -> super.guardar(new TipoFalla(aLong(f[0]), f[1], aBooleano(f[2]))));
    }

    @Override
    public synchronized Laboratorio guardar(Laboratorio laboratorio) {
        Laboratorio guardado = super.guardar(laboratorio);
        tablaLaboratorios.escribir(laboratorios().stream().map(l -> new String[] {
            texto(l.getId()), l.getNombre(), l.getUbicacion(), booleano(l.isActivo())}).toList());
        return guardado;
    }

    @Override
    public synchronized Equipo guardar(Equipo equipo) {
        Equipo guardado = super.guardar(equipo);
        tablaEquipos.escribir(equipos().stream().map(e -> new String[] {
            texto(e.getId()), texto(e.getLaboratorioId()), e.getCodigo(), e.getDescripcion(), booleano(e.isActivo())})
            .toList());
        return guardado;
    }

    @Override
    public synchronized TipoFalla guardar(TipoFalla tipo) {
        TipoFalla guardado = super.guardar(tipo);
        tablaTipos.escribir(tiposDeFalla().stream().map(t -> new String[] {
            texto(t.getId()), t.getNombre(), booleano(t.isActivo())}).toList());
        return guardado;
    }
}
