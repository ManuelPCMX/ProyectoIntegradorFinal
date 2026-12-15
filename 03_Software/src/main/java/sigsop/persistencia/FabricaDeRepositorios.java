package sigsop.persistencia;

import java.nio.file.Path;

/**
 * Fábrica de repositorios (patrón Abstract Factory simplificado): según la
 * configuración {@code persistencia.tipo} entrega la familia completa de
 * repositorios en memoria o en archivos, sin que los servicios conozcan la
 * implementación concreta.
 */
public interface FabricaDeRepositorios {

    /** @return repositorio de usuarios */
    RepositorioUsuarios usuarios();

    /** @return repositorio de catálogos */
    RepositorioCatalogos catalogos();

    /** @return repositorio de solicitudes */
    RepositorioSolicitudes solicitudes();

    /** @return repositorio de notificaciones */
    RepositorioNotificaciones notificaciones();

    /**
     * Crea la fábrica indicada por la configuración.
     *
     * @param tipo       «memoria» o «archivo»
     * @param directorio directorio de datos (solo para «archivo»)
     * @return fábrica con repositorios ya creados
     */
    static FabricaDeRepositorios crear(String tipo, Path directorio) {
        return switch (tipo == null ? "archivo" : tipo.trim().toLowerCase()) {
            case "memoria" -> new Familia(new RepositorioUsuariosEnMemoria(), new RepositorioCatalogosEnMemoria(),
                    new RepositorioSolicitudesEnMemoria(), new RepositorioNotificacionesEnMemoria());
            case "archivo" -> new Familia(new RepositorioUsuariosEnArchivo(directorio),
                    new RepositorioCatalogosEnArchivo(directorio), new RepositorioSolicitudesEnArchivo(directorio),
                    new RepositorioNotificacionesEnArchivo(directorio));
            default -> throw new IllegalArgumentException("persistencia.tipo desconocido: " + tipo
                    + " (valores válidos: memoria, archivo)");
        };
    }

    /**
     * Familia concreta de repositorios.
     *
     * @param usuarios       repositorio de usuarios
     * @param catalogos      repositorio de catálogos
     * @param solicitudes    repositorio de solicitudes
     * @param notificaciones repositorio de notificaciones
     */
    record Familia(RepositorioUsuarios usuarios, RepositorioCatalogos catalogos, RepositorioSolicitudes solicitudes,
                   RepositorioNotificaciones notificaciones) implements FabricaDeRepositorios {
    }
}
