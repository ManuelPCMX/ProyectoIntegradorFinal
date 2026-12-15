package sigsop;

import sigsop.config.InformacionDeVersion;

/**
 * Punto de entrada de SIGSOP-Lab (Sistema de Gestión de Solicitudes de Soporte
 * Técnico de Laboratorios de Informática).
 */
public final class Aplicacion {

    private Aplicacion() {
    }

    /**
     * Inicia la aplicación.
     *
     * @param argumentos argumentos de línea de comandos
     */
    public static void main(String[] argumentos) {
        System.out.println("SIGSOP-Lab " + InformacionDeVersion.version());
    }
}
