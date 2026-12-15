package sigsop.servicios;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import sigsop.dominio.AccesoDenegado;
import sigsop.dominio.Equipo;
import sigsop.dominio.ErrorDeValidacion;
import sigsop.dominio.EstadoSolicitud;
import sigsop.dominio.EventoHistorial;
import sigsop.dominio.Laboratorio;
import sigsop.dominio.NoEncontrado;
import sigsop.dominio.OperacionNoPermitida;
import sigsop.dominio.Prioridad;
import sigsop.dominio.Rol;
import sigsop.dominio.Solicitud;
import sigsop.dominio.TipoEvento;
import sigsop.dominio.TipoFalla;
import sigsop.dominio.Usuario;
import sigsop.dominio.Vinculacion;
import sigsop.notificaciones.EventoDeSolicitud;
import sigsop.notificaciones.PublicadorDeEventos;
import sigsop.persistencia.RepositorioCatalogos;
import sigsop.persistencia.RepositorioSolicitudes;
import sigsop.persistencia.RepositorioUsuarios;

/**
 * Casos de uso del ciclo de vida de una solicitud: registrar (CU-01), consultar
 * (CU-02), asignar (CU-03), dar seguimiento (CU-04) y cerrar (CU-05). Aplica las
 * reglas de negocio RN-01 a RN-04, registra el historial y publica los hechos que
 * deben notificarse (CU-06).
 */
public final class ServicioSolicitudes {

    private final RepositorioSolicitudes solicitudes;
    private final RepositorioCatalogos catalogos;
    private final RepositorioUsuarios usuarios;
    private final PublicadorDeEventos publicador;
    private final Clock reloj;

    /**
     * Crea el servicio.
     *
     * @param solicitudes repositorio de solicitudes
     * @param catalogos   repositorio de catálogos
     * @param usuarios    repositorio de usuarios
     * @param publicador  publicador de hechos (Observer)
     * @param reloj       reloj del sistema
     */
    public ServicioSolicitudes(RepositorioSolicitudes solicitudes, RepositorioCatalogos catalogos,
                               RepositorioUsuarios usuarios, PublicadorDeEventos publicador, Clock reloj) {
        this.solicitudes = solicitudes;
        this.catalogos = catalogos;
        this.usuarios = usuarios;
        this.publicador = publicador;
        this.reloj = reloj;
    }

    // ------------------------------------------------------------------ CU-01 registrar

    /**
     * Registra una solicitud (RF-01). Si existen solicitudes abiertas con la misma
     * falla y el usuario no confirmó que es distinta, no se guarda y se devuelven los
     * posibles duplicados (RF-02).
     *
     * @param actor              usuario autenticado
     * @param datos              datos capturados
     * @param confirmadaDistinta {@code true} si el usuario ya indicó «Es distinta»
     * @return solicitud creada o posibles duplicados
     * @throws ErrorDeValidacion si faltan datos obligatorios (RN-01)
     */
    public synchronized ResultadoRegistro registrar(Usuario actor, DatosNuevaSolicitud datos, boolean confirmadaDistinta) {
        Permisos.exigirSesion(actor);
        Map<String, String> errores = new LinkedHashMap<>();
        Long laboratorioId = Textos.aId(datos.laboratorio());
        Laboratorio laboratorio = laboratorioId == null ? null
                : catalogos.laboratorio(laboratorioId).filter(Laboratorio::isActivo).orElse(null);
        if (laboratorio == null) {
            errores.put("laboratorio", "Seleccione el laboratorio.");
        }
        Long equipoId = null;
        String equipo = Textos.limpiar(datos.equipo());
        if (equipo.isEmpty()) {
            errores.put("equipo", "Seleccione el equipo o «Sin equipo específico».");
        } else if (!DatosNuevaSolicitud.SIN_EQUIPO.equals(equipo)) {
            equipoId = Textos.aId(equipo);
            Equipo encontrado = equipoId == null ? null
                    : catalogos.equipo(equipoId).filter(Equipo::isActivo).orElse(null);
            if (encontrado == null || (laboratorio != null && encontrado.getLaboratorioId() != laboratorio.getId())) {
                errores.put("equipo", "El equipo no pertenece al laboratorio seleccionado.");
            }
        }
        Long tipoId = Textos.aId(datos.tipoFalla());
        TipoFalla tipo = tipoId == null ? null : catalogos.tipoDeFalla(tipoId).filter(TipoFalla::isActivo).orElse(null);
        if (tipo == null) {
            errores.put("tipoFalla", "Seleccione el tipo de falla.");
        }
        String descripcion = Textos.limpiar(datos.descripcion());
        if (descripcion.length() < DatosNuevaSolicitud.DESCRIPCION_MINIMA) {
            errores.put("descripcion", "Describa la falla con al menos " + DatosNuevaSolicitud.DESCRIPCION_MINIMA + " caracteres.");
        } else if (descripcion.length() > DatosNuevaSolicitud.DESCRIPCION_MAXIMA) {
            errores.put("descripcion", "La descripción admite como máximo " + DatosNuevaSolicitud.DESCRIPCION_MAXIMA + " caracteres.");
        }
        String impacto = Textos.limpiar(datos.impacto()).toLowerCase();
        if (!impacto.equals("si") && !impacto.equals("no")) {
            errores.put("impacto", "Indique si la falla afecta una clase en curso o deja el laboratorio sin servicio.");
        }
        if (!errores.isEmpty()) {
            throw new ErrorDeValidacion(errores);
        }

        List<Solicitud> duplicados = buscarPosiblesDuplicados(laboratorioId, equipoId, tipoId);
        if (!duplicados.isEmpty() && !confirmadaDistinta) {
            return new ResultadoRegistro(null, duplicados);
        }

        LocalDateTime ahora = LocalDateTime.now(reloj);
        Solicitud nueva = new Solicitud(solicitudes.siguienteFolio(ahora.getYear()), actor.getId(), laboratorioId,
                equipoId, tipoId, descripcion, impacto.equals("si"), ahora);
        solicitudes.guardar(nueva);
        String detalle = "Solicitud registrada" + (nueva.isAfectaServicio() ? " con impacto: prioridad Alta (RN-03)." : ".");
        if (!duplicados.isEmpty()) {
            detalle += " El usuario indicó que es distinta de: "
                    + duplicados.stream().map(Solicitud::getFolio).collect(Collectors.joining(", ")) + ".";
        }
        registrarEvento(nueva, actor, TipoEvento.REGISTRO, null, EstadoSolicitud.REGISTRADA, detalle);
        publicador.publicar(new EventoDeSolicitud(EventoDeSolicitud.Tipo.REGISTRADA, nueva, ahora));
        return new ResultadoRegistro(nueva, List.of());
    }

    /**
     * Solicitudes abiertas con el mismo laboratorio, equipo y tipo de falla (RF-02).
     *
     * @param laboratorioId laboratorio
     * @param equipoId      equipo o {@code null}
     * @param tipoFallaId   tipo de falla
     * @return posibles duplicados
     */
    public List<Solicitud> buscarPosiblesDuplicados(long laboratorioId, Long equipoId, long tipoFallaId) {
        return solicitudes.listar().stream()
                .filter(s -> s.getEstado().estaAbierta())
                .filter(s -> s.esMismaFalla(laboratorioId, equipoId, tipoFallaId))
                .toList();
    }

    /**
     * El usuario indica «Es la misma falla»: se vincula a la solicitud existente y no
     * se crea otra (RF-02, flujo alternativo A2).
     *
     * @param actor usuario autenticado
     * @param folio solicitud existente
     */
    public synchronized void vincular(Usuario actor, String folio) {
        Permisos.exigirSesion(actor);
        Solicitud s = obtener(folio);
        if (!s.getEstado().estaAbierta()) {
            throw new OperacionNoPermitida("La solicitud " + s.getFolio() + " ya está cerrada; registre una nueva.");
        }
        boolean yaVinculado = s.getSolicitanteId() == actor.getId()
                || solicitudes.vinculaciones(s.getFolio()).stream().anyMatch(v -> v.usuarioId() == actor.getId());
        if (yaVinculado) {
            return;
        }
        LocalDateTime ahora = LocalDateTime.now(reloj);
        solicitudes.agregarVinculacion(new Vinculacion(s.getFolio(), actor.getId(), ahora));
        registrarEvento(s, actor, TipoEvento.VINCULACION, null, null,
                actor.getNombreCompleto() + " reportó la misma falla y se vinculó a esta solicitud.");
    }

    // ------------------------------------------------------------------ CU-03 asignar

    /**
     * Asigna o reasigna la solicitud a un técnico (RF-03). Solo el coordinador puede
     * hacerlo (RN-02). Si la solicitud tiene impacto, la prioridad es Alta (RN-03);
     * en otro caso el coordinador elige Media o Baja.
     *
     * @param actor     coordinador
     * @param folio     folio
     * @param tecnicoId técnico responsable
     * @param prioridad prioridad elegida (se ignora si hay impacto)
     */
    public synchronized void asignar(Usuario actor, String folio, long tecnicoId, Prioridad prioridad) {
        Permisos.exigirRol(actor, Rol.COORDINADOR);
        Solicitud s = obtener(folio);
        Usuario tecnico = usuarios.buscarPorId(tecnicoId)
                .filter(u -> u.getRol() == Rol.TECNICO && u.isActivo())
                .orElseThrow(() -> ErrorDeValidacion.de("tecnico", "Seleccione un técnico activo."));
        Prioridad definitiva;
        if (s.isAfectaServicio()) {
            definitiva = Prioridad.ALTA;
        } else if (prioridad == Prioridad.MEDIA || prioridad == Prioridad.BAJA) {
            definitiva = prioridad;
        } else {
            throw ErrorDeValidacion.de("prioridad", "Sin impacto, la prioridad debe ser Media o Baja (RN-03).");
        }

        EstadoSolicitud anterior = s.getEstado();
        LocalDateTime ahora = LocalDateTime.now(reloj);
        switch (anterior) {
            case REGISTRADA -> {
                s.setTecnicoId(tecnico.getId());
                s.setPrioridad(definitiva);
                s.setEstado(EstadoSolicitud.ASIGNADA);
                s.setFechaAsignacion(ahora);
                solicitudes.guardar(s);
                registrarEvento(s, actor, TipoEvento.ASIGNACION, anterior, EstadoSolicitud.ASIGNADA,
                        "Asignada a " + tecnico.getNombreCompleto() + " con prioridad " + definitiva.etiqueta() + ".");
            }
            case ASIGNADA, EN_ATENCION, EN_ESPERA -> {
                String tecnicoAnterior = nombre(s.getTecnicoId());
                s.setTecnicoId(tecnico.getId());
                s.setPrioridad(definitiva);
                solicitudes.guardar(s);
                registrarEvento(s, actor, TipoEvento.REASIGNACION, anterior, anterior,
                        "Reasignada de " + tecnicoAnterior + " a " + tecnico.getNombreCompleto()
                        + " con prioridad " + definitiva.etiqueta() + ".");
            }
            case CERRADA -> throw new OperacionNoPermitida("No se puede asignar una solicitud cerrada.");
            default -> throw new IllegalStateException("Estado desconocido: " + anterior);
        }
        publicador.publicar(new EventoDeSolicitud(EventoDeSolicitud.Tipo.ASIGNADA, s, ahora));
    }

    // ------------------------------------------------------------------ CU-04 seguimiento

    /**
     * El técnico asignado cambia el estado a «En atención» o «En espera» (RF-04).
     *
     * @param actor      técnico asignado
     * @param folio      folio
     * @param nuevo      estado destino
     * @param comentario comentario de avance (opcional)
     */
    public synchronized void cambiarEstado(Usuario actor, String folio, EstadoSolicitud nuevo, String comentario) {
        Permisos.exigirRol(actor, Rol.TECNICO);
        Solicitud s = obtener(folio);
        exigirTecnicoAsignado(actor, s);
        EstadoSolicitud anterior = s.getEstado();
        boolean permitido = switch (anterior) {
            case ASIGNADA -> nuevo == EstadoSolicitud.EN_ATENCION;
            case EN_ATENCION -> nuevo == EstadoSolicitud.EN_ESPERA;
            case EN_ESPERA -> nuevo == EstadoSolicitud.EN_ATENCION;
            case REGISTRADA, CERRADA -> false;
        };
        if (!permitido) {
            throw new OperacionNoPermitida("No se puede pasar de «" + anterior.etiqueta() + "» a «"
                    + (nuevo == null ? "?" : nuevo.etiqueta()) + "».");
        }
        s.setEstado(nuevo);
        solicitudes.guardar(s);
        String texto = Textos.limpiar(comentario);
        registrarEvento(s, actor, TipoEvento.CAMBIO_ESTADO, anterior, nuevo, texto.isEmpty() ? null : texto);
    }

    /**
     * Agrega un comentario de avance sin cambiar el estado (RF-04).
     *
     * @param actor      técnico asignado o coordinador
     * @param folio      folio
     * @param comentario texto del comentario
     */
    public synchronized void comentar(Usuario actor, String folio, String comentario) {
        Permisos.exigirRol(actor, Rol.TECNICO, Rol.COORDINADOR);
        Solicitud s = obtener(folio);
        if (actor.getRol() == Rol.TECNICO) {
            exigirTecnicoAsignado(actor, s);
        }
        String texto = Textos.limpiar(comentario);
        if (texto.isEmpty() || texto.length() > 1000) {
            throw ErrorDeValidacion.de("comentario", "Escriba un comentario de 1 a 1000 caracteres.");
        }
        switch (s.getEstado()) {
            case CERRADA -> throw new OperacionNoPermitida("La solicitud está cerrada; no admite comentarios.");
            default -> registrarEvento(s, actor, TipoEvento.COMENTARIO, s.getEstado(), s.getEstado(), texto);
        }
    }

    // ------------------------------------------------------------------ CU-05 cerrar

    /**
     * Cierra la solicitud registrando la solución (RF-07). Solo el técnico asignado o
     * el coordinador pueden cerrar y siempre con solución (RN-04).
     *
     * @param actor    técnico asignado o coordinador
     * @param folio    folio
     * @param solucion solución aplicada
     */
    public synchronized void cerrar(Usuario actor, String folio, String solucion) {
        Permisos.exigirRol(actor, Rol.TECNICO, Rol.COORDINADOR);
        Solicitud s = obtener(folio);
        if (actor.getRol() == Rol.TECNICO) {
            exigirTecnicoAsignado(actor, s);
        }
        String texto = Textos.limpiar(solucion);
        if (texto.length() < 10) {
            throw ErrorDeValidacion.de("solucion", "Describa la solución aplicada (al menos 10 caracteres) para cerrar.");
        }
        EstadoSolicitud anterior = s.getEstado();
        switch (anterior) {
            case ASIGNADA, EN_ATENCION, EN_ESPERA -> {
                LocalDateTime ahora = LocalDateTime.now(reloj);
                s.setEstado(EstadoSolicitud.CERRADA);
                s.setSolucion(texto);
                s.setFechaCierre(ahora);
                s.setCerradaPorId(actor.getId());
                solicitudes.guardar(s);
                registrarEvento(s, actor, TipoEvento.CIERRE, anterior, EstadoSolicitud.CERRADA, texto);
                publicador.publicar(new EventoDeSolicitud(EventoDeSolicitud.Tipo.CERRADA, s, ahora));
            }
            case REGISTRADA -> throw new OperacionNoPermitida("Asigne la solicitud antes de cerrarla.");
            case CERRADA -> throw new OperacionNoPermitida("La solicitud ya está cerrada.");
            default -> throw new IllegalStateException("Estado desconocido: " + anterior);
        }
    }

    // ------------------------------------------------------------------ CU-02 consultar

    /**
     * Devuelve una solicitud si el actor puede verla (RF-06, RNF-03).
     *
     * @param actor usuario autenticado
     * @param folio folio
     * @return la solicitud
     * @throws AccesoDenegado si no tiene permiso
     */
    public Solicitud consultar(Usuario actor, String folio) {
        Permisos.exigirSesion(actor);
        Solicitud s = obtener(folio);
        if (!puedeVer(actor, s)) {
            throw new AccesoDenegado("Acceso denegado: la solicitud no le pertenece.");
        }
        return s;
    }

    /**
     * Historial de una solicitud visible para el actor.
     *
     * @param actor usuario autenticado
     * @param folio folio
     * @return eventos en orden cronológico
     */
    public List<EventoHistorial> historial(Usuario actor, String folio) {
        return solicitudes.historial(consultar(actor, folio).getFolio());
    }

    /**
     * Solicitudes que el actor puede ver: todas para el coordinador; las asignadas y
     * las propias para el técnico; las propias y vinculadas para los demás.
     *
     * @param actor usuario autenticado
     * @return solicitudes de la más reciente a la más antigua
     */
    public List<Solicitud> listarVisibles(Usuario actor) {
        Permisos.exigirSesion(actor);
        return solicitudes.listar().stream().filter(s -> puedeVer(actor, s))
                .sorted(Comparator.comparing(Solicitud::getFechaRegistro).thenComparing(Solicitud::getFolio).reversed())
                .toList();
    }

    /**
     * Regla de visibilidad (RF-04, RF-06).
     *
     * @param actor usuario
     * @param s     solicitud
     * @return {@code true} si puede verla
     */
    public boolean puedeVer(Usuario actor, Solicitud s) {
        if (actor.getRol() == Rol.COORDINADOR || s.getSolicitanteId() == actor.getId()) {
            return true;
        }
        if (actor.getRol() == Rol.TECNICO && s.getTecnicoId() != null && s.getTecnicoId() == actor.getId()) {
            return true;
        }
        Set<String> vinculadas = solicitudes.vinculacionesDeUsuario(actor.getId()).stream()
                .map(Vinculacion::folio).collect(Collectors.toSet());
        return vinculadas.contains(s.getFolio());
    }

    // ------------------------------------------------------------------ apoyo

    private Solicitud obtener(String folio) {
        return solicitudes.buscar(folio).orElseThrow(() -> new NoEncontrado("No existe la solicitud " + folio + "."));
    }

    private void exigirTecnicoAsignado(Usuario actor, Solicitud s) {
        if (s.getTecnicoId() == null || s.getTecnicoId() != actor.getId()) {
            throw new AccesoDenegado("Acceso denegado: la solicitud no está asignada a usted.");
        }
    }

    private String nombre(Long usuarioId) {
        return usuarioId == null ? "(sin técnico)"
                : usuarios.buscarPorId(usuarioId).map(Usuario::getNombreCompleto).orElse("usuario " + usuarioId);
    }

    private void registrarEvento(Solicitud s, Usuario actor, TipoEvento tipo, EstadoSolicitud anterior,
                                 EstadoSolicitud nuevo, String detalle) {
        solicitudes.agregarEvento(new EventoHistorial(0, s.getFolio(), LocalDateTime.now(reloj), actor.getId(), tipo,
                anterior, nuevo, detalle));
    }
}
