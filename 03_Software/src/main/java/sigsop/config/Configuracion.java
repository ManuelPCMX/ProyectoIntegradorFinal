package sigsop.config;

import java.io.IOException;
import java.io.Reader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.EnumSet;
import java.util.Locale;
import java.util.Map;
import java.util.Properties;
import java.util.Set;
import sigsop.dominio.HorarioAtencion;

/**
 * Configuración de SIGSOP-Lab. Prioridad de los valores: variable de entorno
 * ({@code SIGSOP_SERVIDOR_PUERTO} para {@code servidor.puerto}) &gt; archivo de
 * propiedades &gt; valor por omisión. Ningún secreto se guarda en el código.
 */
public final class Configuracion {

    private static final Map<String, String> OMISIONES = Map.ofEntries(
            Map.entry("servidor.host", "127.0.0.1"),
            Map.entry("servidor.puerto", "8080"),
            Map.entry("servidor.hilos", "32"),
            Map.entry("persistencia.tipo", "bd"),
            Map.entry("bd.url", ""),
            Map.entry("bd.usuario", "sigsop"),
            Map.entry("bd.contrasena", ""),
            Map.entry("datos.directorio", "datos"),
            Map.entry("datos.semilla", "true"),
            Map.entry("sesion.minutosInactividad", "30"),
            Map.entry("seguridad.intentosMaximos", "5"),
            Map.entry("seguridad.minutosBloqueo", "15"),
            Map.entry("seguridad.iteracionesPbkdf2", "600000"),
            Map.entry("seguridad.cookieSegura", "false"),
            Map.entry("horario.dias", "lunes,martes,miercoles,jueves,viernes,sabado"),
            Map.entry("horario.inicio", "07:00"),
            Map.entry("horario.fin", "21:00"),
            Map.entry("reglas.minutosAsignacionAlta", "30"),
            Map.entry("notificaciones.buzon", "correos-salientes.txt"));

    private final Properties propiedades;
    private final Map<String, String> entorno;

    /**
     * Crea la configuración.
     *
     * @param propiedades valores del archivo
     * @param entorno     variables de entorno
     */
    public Configuracion(Properties propiedades, Map<String, String> entorno) {
        this.propiedades = propiedades;
        this.entorno = entorno;
    }

    /**
     * Carga la configuración desde un archivo (si existe) y el entorno del proceso.
     *
     * @param archivo ruta del archivo de propiedades (puede no existir)
     * @return configuración
     */
    public static Configuracion cargar(Path archivo) {
        Properties p = new Properties();
        if (archivo != null && Files.exists(archivo)) {
            try (Reader lector = Files.newBufferedReader(archivo, StandardCharsets.UTF_8)) {
                p.load(lector);
            } catch (IOException e) {
                throw new UncheckedIOException("No se pudo leer la configuración " + archivo, e);
            }
        }
        return new Configuracion(p, System.getenv());
    }

    /**
     * Configuración solo con valores dados (pruebas).
     *
     * @param valores valores clave-valor
     * @return configuración
     */
    public static Configuracion de(Map<String, String> valores) {
        Properties p = new Properties();
        p.putAll(valores);
        return new Configuracion(p, Map.of());
    }

    /**
     * Valor de una clave.
     *
     * @param clave clave
     * @return valor efectivo
     */
    public String texto(String clave) {
        String variable = "SIGSOP_" + clave.toUpperCase(Locale.ROOT).replace('.', '_');
        String valor = entorno.get(variable);
        if (valor == null || valor.isBlank()) {
            valor = propiedades.getProperty(clave);
        }
        if (valor == null || valor.isBlank()) {
            valor = OMISIONES.get(clave);
        }
        if (valor == null) {
            throw new IllegalArgumentException("Clave de configuración desconocida: " + clave);
        }
        return valor.trim();
    }

    /**
     * Valor numérico de una clave.
     *
     * @param clave clave
     * @return entero
     */
    public int entero(String clave) {
        try {
            return Integer.parseInt(texto(clave));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("La clave " + clave + " debe ser numérica: " + texto(clave), e);
        }
    }

    /**
     * Valor lógico de una clave.
     *
     * @param clave clave
     * @return booleano
     */
    public boolean booleano(String clave) {
        return Boolean.parseBoolean(texto(clave));
    }

    /** @return directorio de datos */
    public Path directorioDeDatos() {
        return Path.of(texto("datos.directorio"));
    }

    /**
     * URL de la base de datos. Sin {@code bd.url} se usa una base H2 en el directorio de
     * datos; WRITE_DELAY=0 hace que cada transacción confirmada se escriba de inmediato.
     *
     * @return URL de JDBC
     */
    public String urlDeBaseDeDatos() {
        String url = texto("bd.url");
        return !url.isEmpty() ? url : "jdbc:h2:file:"
                + directorioDeDatos().toAbsolutePath().normalize().resolve("sigsop").toString().replace('\\', '/')
                + ";WRITE_DELAY=0;DB_CLOSE_ON_EXIT=FALSE;TRACE_LEVEL_FILE=0";
    }

    /** @return horario de atención configurado */
    public HorarioAtencion horario() {
        Set<DayOfWeek> dias = EnumSet.noneOf(DayOfWeek.class);
        for (String dia : texto("horario.dias").split(",")) {
            dias.add(dia(dia.trim().toLowerCase(Locale.ROOT)));
        }
        return new HorarioAtencion(dias, LocalTime.parse(texto("horario.inicio")), LocalTime.parse(texto("horario.fin")));
    }

    private static DayOfWeek dia(String nombre) {
        return switch (nombre) {
            case "lunes" -> DayOfWeek.MONDAY;
            case "martes" -> DayOfWeek.TUESDAY;
            case "miercoles", "miércoles" -> DayOfWeek.WEDNESDAY;
            case "jueves" -> DayOfWeek.THURSDAY;
            case "viernes" -> DayOfWeek.FRIDAY;
            case "sabado", "sábado" -> DayOfWeek.SATURDAY;
            case "domingo" -> DayOfWeek.SUNDAY;
            default -> throw new IllegalArgumentException("Día no válido en horario.dias: " + nombre);
        };
    }
}
