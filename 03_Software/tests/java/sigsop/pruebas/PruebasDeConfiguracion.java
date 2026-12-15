package sigsop.pruebas;

import static sigsop.pruebas.Verificador.esVerdadero;

import sigsop.config.InformacionDeVersion;

/** Pruebas de la configuración y de la identificación de la versión. */
final class PruebasDeConfiguracion {

    private PruebasDeConfiguracion() {
    }

    static void ejecutar(Verificador v) {
        v.grupo("Configuración y versión", "Unitaria");
        v.prueba("CP-00", "La versión del producto se lee del classpath generado en la construcción", () -> {
            String version = InformacionDeVersion.version();
            esVerdadero(version.matches("\\d+\\.\\d+\\.\\d+.*"), "versión semántica inválida: " + version);
        });
    }
}
