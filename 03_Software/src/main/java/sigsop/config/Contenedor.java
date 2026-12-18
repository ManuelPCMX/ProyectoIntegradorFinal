package sigsop.config;

import java.nio.file.Files;
import java.time.Clock;
import java.util.logging.Level;
import java.util.logging.Logger;
import sigsop.notificaciones.NotificadorEnAplicacion;
import sigsop.notificaciones.NotificadorPorCorreo;
import sigsop.notificaciones.PublicadorDeEventos;
import sigsop.persistencia.ErrorDePersistencia;
import sigsop.persistencia.FabricaDeRepositorios;
import sigsop.servicios.CifradorDeContrasenas;
import sigsop.servicios.ServicioAutenticacion;
import sigsop.servicios.ServicioCatalogos;
import sigsop.servicios.ServicioReportes;
import sigsop.servicios.ServicioSolicitudes;
import sigsop.servicios.ServicioUsuarios;

/**
 * Raíz de composición (inyección de dependencias manual): es el único lugar que
 * conoce las clases concretas. Crea los repositorios según la configuración, los
 * servicios y los oyentes de notificación, y los conecta por constructor.
 */
public final class Contenedor implements AutoCloseable {

    private static final Logger REGISTRO = Logger.getLogger(Contenedor.class.getName());

    private final Configuracion configuracion;
    private final FabricaDeRepositorios repositorios;
    private final ServicioAutenticacion autenticacion;
    private final ServicioUsuarios usuarios;
    private final ServicioCatalogos catalogos;
    private final ServicioSolicitudes solicitudes;
    private final ServicioReportes reportes;

    /**
     * Construye el grafo de objetos.
     *
     * @param configuracion configuración
     * @param reloj         reloj (el del sistema en producción, uno fijo en pruebas)
     */
    public Contenedor(Configuracion configuracion, Clock reloj) {
        this.configuracion = configuracion;
        this.repositorios = FabricaDeRepositorios.crear(configuracion.texto("persistencia.tipo"),
                () -> PreparadorDeDatos.preparar(configuracion));

        CifradorDeContrasenas cifrador = new CifradorDeContrasenas(configuracion.entero("seguridad.iteracionesPbkdf2"));
        this.autenticacion = new ServicioAutenticacion(repositorios.usuarios(), cifrador, reloj,
                configuracion.entero("seguridad.intentosMaximos"), configuracion.entero("seguridad.minutosBloqueo"));
        this.usuarios = new ServicioUsuarios(repositorios.usuarios(), cifrador);
        this.catalogos = new ServicioCatalogos(repositorios.catalogos());

        PublicadorDeEventos publicador = new PublicadorDeEventos();
        publicador.suscribir(new NotificadorEnAplicacion(repositorios.notificaciones(), repositorios.solicitudes()));
        publicador.suscribir(new NotificadorPorCorreo(
                configuracion.directorioDeDatos().resolve(configuracion.texto("notificaciones.buzon")),
                repositorios.usuarios(), repositorios.solicitudes()));

        this.solicitudes = new ServicioSolicitudes(repositorios.solicitudes(), repositorios.catalogos(),
                repositorios.usuarios(), repositorios.transacciones(), publicador, reloj);
        this.reportes = new ServicioReportes(repositorios.solicitudes(), catalogos, usuarios, configuracion.horario(),
                configuracion.entero("reglas.minutosAsignacionAlta"), reloj);
    }

    /** @return configuración */
    public Configuracion configuracion() { return configuracion; }
    /** @return repositorios */
    public FabricaDeRepositorios repositorios() { return repositorios; }
    /** @return servicio de autenticación */
    public ServicioAutenticacion autenticacion() { return autenticacion; }
    /** @return servicio de usuarios */
    public ServicioUsuarios usuarios() { return usuarios; }
    /** @return servicio de catálogos */
    public ServicioCatalogos catalogos() { return catalogos; }
    /** @return servicio de solicitudes */
    public ServicioSolicitudes solicitudes() { return solicitudes; }
    /** @return servicio de reportes */
    public ServicioReportes reportes() { return reportes; }

    /**
     * Comprueba el almacenamiento para el punto de salud.
     *
     * @return {@code true} si se puede escribir en el directorio de datos y la base responde
     */
    public boolean almacenamientoDisponible() {
        if ("memoria".equalsIgnoreCase(configuracion.texto("persistencia.tipo"))) {
            return true;
        }
        try {
            repositorios.usuarios().buscarPorId(0);
            return Files.isWritable(configuracion.directorioDeDatos());
        } catch (ErrorDePersistencia e) {
            REGISTRO.log(Level.SEVERE, "La base de datos no responde", e);
            return false;
        }
    }

    /** Cierra la base de datos. */
    @Override
    public void close() { repositorios.close(); }
}
