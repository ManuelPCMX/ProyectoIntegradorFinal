package sigsop.pruebas;

import static sigsop.pruebas.Verificador.esVerdadero;
import static sigsop.pruebas.Verificador.lanza;
import static sigsop.pruebas.Verificador.sonIguales;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.DayOfWeek;
import java.util.Map;
import java.util.Properties;
import sigsop.config.Configuracion;
import sigsop.config.InformacionDeVersion;

/** Pruebas de la configuración y de la identificación de la versión. */
final class PruebasDeConfiguracion {

    private PruebasDeConfiguracion() {
    }

    static void ejecutar(Verificador v) {
        v.grupo("Configuración y versión", "Unitaria");
        v.prueba("CP-29", "Configuración: entorno > archivo > omisión; valores inválidos fallan con mensaje claro; versión legible", () -> {
            Properties archivo = new Properties();
            archivo.setProperty("servidor.puerto", "9090");
            archivo.setProperty("horario.dias", "lunes, viernes");
            Configuracion c = new Configuracion(archivo, Map.of("SIGSOP_SERVIDOR_PUERTO", "7070"));
            sonIguales(7070, c.entero("servidor.puerto"), "la variable de entorno tiene prioridad");
            sonIguales(30, c.entero("sesion.minutosInactividad"), "valor por omisión");
            esVerdadero(c.horario().getDias().equals(java.util.EnumSet.of(DayOfWeek.MONDAY, DayOfWeek.FRIDAY)), "días configurados");
            Configuracion mala = Configuracion.de(Map.of("servidor.puerto", "ochenta", "horario.dias", "feriado"));
            lanza(IllegalArgumentException.class, () -> mala.entero("servidor.puerto"));
            lanza(IllegalArgumentException.class, mala::horario);
            lanza(IllegalArgumentException.class, () -> c.texto("clave.inexistente"));
            Path ejemplo = Path.of("config", "sigsop.properties.ejemplo");
            if (Files.exists(ejemplo)) {
                sonIguales(8080, Configuracion.cargar(ejemplo).entero("servidor.puerto"), "el archivo de ejemplo es válido");
            }
            String version = InformacionDeVersion.version();
            esVerdadero(version.matches("\\d+\\.\\d+\\.\\d+.*"), "versión semántica: " + version);
        });
    }
}
