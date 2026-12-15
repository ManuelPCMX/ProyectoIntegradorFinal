package sigsop.servicios;

import java.util.List;
import sigsop.dominio.Equipo;
import sigsop.dominio.ErrorDeValidacion;
import sigsop.dominio.Laboratorio;
import sigsop.dominio.NoEncontrado;
import sigsop.dominio.Rol;
import sigsop.dominio.TipoFalla;
import sigsop.dominio.Usuario;
import sigsop.persistencia.RepositorioCatalogos;

/** Consulta y administración de laboratorios, equipos y tipos de falla (RF-09). */
public final class ServicioCatalogos {

    private final RepositorioCatalogos catalogos;

    /**
     * Crea el servicio.
     *
     * @param catalogos repositorio de catálogos
     */
    public ServicioCatalogos(RepositorioCatalogos catalogos) {
        this.catalogos = catalogos;
    }

    /** @return todos los laboratorios */
    public List<Laboratorio> laboratorios() { return catalogos.laboratorios(); }
    /** @return todos los equipos */
    public List<Equipo> equipos() { return catalogos.equipos(); }
    /** @return todos los tipos de falla */
    public List<TipoFalla> tiposDeFalla() { return catalogos.tiposDeFalla(); }
    /** @return laboratorios activos */
    public List<Laboratorio> laboratoriosActivos() { return laboratorios().stream().filter(Laboratorio::isActivo).toList(); }
    /** @return equipos activos */
    public List<Equipo> equiposActivos() { return equipos().stream().filter(Equipo::isActivo).toList(); }
    /** @return tipos de falla activos */
    public List<TipoFalla> tiposActivos() { return tiposDeFalla().stream().filter(TipoFalla::isActivo).toList(); }

    /**
     * @param id identificador
     * @return nombre del laboratorio o «—»
     */
    public String nombreLaboratorio(long id) {
        return catalogos.laboratorio(id).map(Laboratorio::getNombre).orElse("—");
    }

    /**
     * @param id identificador o {@code null}
     * @return código del equipo o «Sin equipo específico»
     */
    public String nombreEquipo(Long id) {
        return id == null ? "Sin equipo específico" : catalogos.equipo(id).map(Equipo::getCodigo).orElse("—");
    }

    /**
     * @param id identificador
     * @return nombre del tipo de falla o «—»
     */
    public String nombreTipo(long id) {
        return catalogos.tipoDeFalla(id).map(TipoFalla::getNombre).orElse("—");
    }

    /**
     * Agrega un laboratorio.
     *
     * @param actor     administrador
     * @param nombre    nombre único
     * @param ubicacion ubicación
     * @return laboratorio creado
     */
    public synchronized Laboratorio agregarLaboratorio(Usuario actor, String nombre, String ubicacion) {
        Permisos.exigirRol(actor, Rol.ADMINISTRADOR);
        String n = validarNombre(nombre, "nombre");
        if (laboratorios().stream().anyMatch(l -> l.getNombre().equalsIgnoreCase(n))) {
            throw ErrorDeValidacion.de("nombre", "Ya existe un laboratorio con ese nombre.");
        }
        return catalogos.guardar(new Laboratorio(0, n, Textos.limpiar(ubicacion), true));
    }

    /**
     * Agrega un equipo a un laboratorio.
     *
     * @param actor       administrador
     * @param laboratorio identificador del laboratorio
     * @param codigo      código único
     * @param descripcion descripción
     * @return equipo creado
     */
    public synchronized Equipo agregarEquipo(Usuario actor, String laboratorio, String codigo, String descripcion) {
        Permisos.exigirRol(actor, Rol.ADMINISTRADOR);
        Long labId = Textos.aId(laboratorio);
        if (labId == null || catalogos.laboratorio(labId).isEmpty()) {
            throw ErrorDeValidacion.de("laboratorio", "Seleccione el laboratorio.");
        }
        String c = validarNombre(codigo, "codigo");
        if (equipos().stream().anyMatch(e -> e.getCodigo().equalsIgnoreCase(c))) {
            throw ErrorDeValidacion.de("codigo", "Ya existe un equipo con ese código.");
        }
        return catalogos.guardar(new Equipo(0, labId, c, Textos.limpiar(descripcion), true));
    }

    /**
     * Agrega un tipo de falla.
     *
     * @param actor  administrador
     * @param nombre nombre único
     * @return tipo creado
     */
    public synchronized TipoFalla agregarTipo(Usuario actor, String nombre) {
        Permisos.exigirRol(actor, Rol.ADMINISTRADOR);
        String n = validarNombre(nombre, "nombre");
        if (tiposDeFalla().stream().anyMatch(t -> t.getNombre().equalsIgnoreCase(n))) {
            throw ErrorDeValidacion.de("nombre", "Ya existe un tipo de falla con ese nombre.");
        }
        return catalogos.guardar(new TipoFalla(0, n, true));
    }

    /**
     * Modifica el nombre (o código) y la descripción/ubicación de un elemento.
     *
     * @param actor    administrador
     * @param catalogo «laboratorio», «equipo» o «tipo»
     * @param id       identificador
     * @param nombre   nuevo nombre o código
     * @param detalle  nueva ubicación o descripción (se ignora para tipos)
     */
    public synchronized void modificar(Usuario actor, String catalogo, long id, String nombre, String detalle) {
        Permisos.exigirRol(actor, Rol.ADMINISTRADOR);
        String n = validarNombre(nombre, "nombre");
        switch (catalogo) {
            case "laboratorio" -> {
                Laboratorio l = catalogos.laboratorio(id).orElseThrow(() -> new NoEncontrado("Laboratorio inexistente."));
                l.setNombre(n);
                l.setUbicacion(Textos.limpiar(detalle));
                catalogos.guardar(l);
            }
            case "equipo" -> {
                Equipo e = catalogos.equipo(id).orElseThrow(() -> new NoEncontrado("Equipo inexistente."));
                e.setCodigo(n);
                e.setDescripcion(Textos.limpiar(detalle));
                catalogos.guardar(e);
            }
            case "tipo" -> {
                TipoFalla t = catalogos.tipoDeFalla(id).orElseThrow(() -> new NoEncontrado("Tipo inexistente."));
                t.setNombre(n);
                catalogos.guardar(t);
            }
            default -> throw new NoEncontrado("Catálogo inexistente: " + catalogo);
        }
    }

    /**
     * Da de baja (lógica) o reactiva un elemento de catálogo.
     *
     * @param actor    administrador
     * @param catalogo «laboratorio», «equipo» o «tipo»
     * @param id       identificador
     * @param activo   nuevo estado
     */
    public synchronized void cambiarActivo(Usuario actor, String catalogo, long id, boolean activo) {
        Permisos.exigirRol(actor, Rol.ADMINISTRADOR);
        switch (catalogo) {
            case "laboratorio" -> catalogos.laboratorio(id).ifPresentOrElse(l -> {
                l.setActivo(activo);
                catalogos.guardar(l);
            }, () -> { throw new NoEncontrado("Laboratorio inexistente."); });
            case "equipo" -> catalogos.equipo(id).ifPresentOrElse(e -> {
                e.setActivo(activo);
                catalogos.guardar(e);
            }, () -> { throw new NoEncontrado("Equipo inexistente."); });
            case "tipo" -> catalogos.tipoDeFalla(id).ifPresentOrElse(t -> {
                t.setActivo(activo);
                catalogos.guardar(t);
            }, () -> { throw new NoEncontrado("Tipo inexistente."); });
            default -> throw new NoEncontrado("Catálogo inexistente: " + catalogo);
        }
    }

    private static String validarNombre(String valor, String campo) {
        String limpio = Textos.limpiar(valor);
        if (limpio.length() < 2 || limpio.length() > 60) {
            throw ErrorDeValidacion.de(campo, "Escriba de 2 a 60 caracteres.");
        }
        return limpio;
    }
}
