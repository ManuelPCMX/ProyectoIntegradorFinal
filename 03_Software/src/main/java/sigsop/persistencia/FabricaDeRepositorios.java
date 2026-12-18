package sigsop.persistencia;

import java.util.function.Supplier;

/**
 * Fábrica de repositorios (patrón Abstract Factory simplificado): según la
 * configuración {@code persistencia.tipo} entrega la familia completa de
 * repositorios en base de datos o en memoria, sin que los servicios conozcan la
 * implementación concreta.
 */
public interface FabricaDeRepositorios extends AutoCloseable {

    /** @return repositorio de usuarios */
    RepositorioUsuarios usuarios();

    /** @return repositorio de catálogos */
    RepositorioCatalogos catalogos();

    /** @return repositorio de solicitudes */
    RepositorioSolicitudes solicitudes();

    /** @return repositorio de notificaciones */
    RepositorioNotificaciones notificaciones();

    /** @return transacciones sobre estos repositorios */
    Transacciones transacciones();

    /** Libera el almacenamiento. */
    @Override
    void close();

    /**
     * Crea la fábrica indicada por la configuración.
     *
     * @param tipo     «bd» o «memoria»; «archivo», de las versiones 1.0.x, equivale a «bd»
     * @param apertura abre la base de datos (solo se usa con «bd»)
     * @return fábrica con repositorios ya creados
     */
    static FabricaDeRepositorios crear(String tipo, Supplier<BaseDeDatos> apertura) {
        return switch (tipo.trim().toLowerCase()) {
            case "memoria" -> new Familia(new RepositorioUsuariosEnMemoria(), new RepositorioCatalogosEnMemoria(),
                    new RepositorioSolicitudesEnMemoria(), new RepositorioNotificacionesEnMemoria(),
                    Transacciones.SIN_TRANSACCION, () -> { });
            case "bd", "archivo" -> {
                BaseDeDatos bd = apertura.get();
                yield new Familia(new RepositorioUsuariosEnBd(bd), new RepositorioCatalogosEnBd(bd),
                        new RepositorioSolicitudesEnBd(bd), new RepositorioNotificacionesEnBd(bd), bd, bd::close);
            }
            default -> throw new IllegalArgumentException("persistencia.tipo desconocido: " + tipo
                    + " (valores válidos: bd, memoria)");
        };
    }

    /**
     * Familia concreta de repositorios.
     *
     * @param usuarios       repositorio de usuarios
     * @param catalogos      repositorio de catálogos
     * @param solicitudes    repositorio de solicitudes
     * @param notificaciones repositorio de notificaciones
     * @param transacciones  transacciones sobre los repositorios
     * @param cierre         acción que libera el almacenamiento
     */
    record Familia(RepositorioUsuarios usuarios, RepositorioCatalogos catalogos, RepositorioSolicitudes solicitudes,
                   RepositorioNotificaciones notificaciones, Transacciones transacciones, Runnable cierre)
            implements FabricaDeRepositorios {

        @Override
        public void close() {
            cierre.run();
        }
    }
}
