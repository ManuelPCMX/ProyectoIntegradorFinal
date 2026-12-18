package sigsop.config;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.logging.Logger;
import sigsop.dominio.Rol;
import sigsop.dominio.Usuario;
import sigsop.persistencia.BaseDeDatos;
import sigsop.persistencia.ErrorDePersistencia;
import sigsop.persistencia.MigradorTsv;
import sigsop.persistencia.RepositorioUsuariosEnBd;
import sigsop.servicios.CifradorDeContrasenas;
import sigsop.servicios.ServicioAutenticacion;

/**
 * Abre la base de datos y la deja lista: crea las tablas que falten y, si no tiene
 * usuarios, copia los datos de una versión 1.0.x o carga los de demostración. Nunca
 * modifica una base que ya tiene datos.
 */
public final class PreparadorDeDatos {

    private static final Logger REGISTRO = Logger.getLogger(PreparadorDeDatos.class.getName());

    private PreparadorDeDatos() {
    }

    /**
     * Abre la base configurada con su esquema y sus datos iniciales.
     *
     * @param configuracion configuración
     * @return base de datos lista para usarse
     */
    public static BaseDeDatos preparar(Configuracion configuracion) {
        BaseDeDatos bd = abrir(configuracion);
        boolean lista = false;
        try {
            Path directorio = configuracion.directorioDeDatos();
            if (!tieneDatos(bd)) {
                if (MigradorTsv.hayDatos(directorio)) {
                    int filas = MigradorTsv.importar(directorio, bd);
                    REGISTRO.info(() -> "Datos de la versión 1.0.x copiados a la base: " + filas
                            + " filas. Los archivos TSV se conservan sin cambios.");
                } else if (configuracion.booleano("datos.semilla")) {
                    bd.realizar(() -> bd.ejecutarGuion(recurso("/bd/semilla.sql")));
                    REGISTRO.info("Se cargaron los datos ficticios de demostración.");
                }
            }
            lista = true;
            return bd;
        } finally {
            if (!lista) {
                bd.close();
            }
        }
    }

    /**
     * Abre la base configurada y crea las tablas que falten, sin cargar datos.
     *
     * @param configuracion configuración
     * @return base de datos
     */
    public static BaseDeDatos abrir(Configuracion configuracion) {
        BaseDeDatos bd = new BaseDeDatos(configuracion.urlDeBaseDeDatos(), configuracion.texto("bd.usuario"),
                configuracion.texto("bd.contrasena"));
        bd.ejecutarGuion(recurso("/bd/esquema.sql"));
        return bd;
    }

    /**
     * Crea una base sin datos de demostración, solo con la cuenta de administración.
     *
     * @param configuracion configuración
     * @param correo        correo del administrador
     * @param contrasena    contraseña inicial; solo se guarda su hash
     */
    public static void inicializar(Configuracion configuracion, String correo, String contrasena) {
        ServicioAutenticacion.validarPolitica(contrasena);
        try (BaseDeDatos bd = abrir(configuracion)) {
            if (tieneDatos(bd) || MigradorTsv.hayDatos(configuracion.directorioDeDatos())) {
                throw new ErrorDePersistencia(configuracion.directorioDeDatos() + " ya contiene datos; no se modificó.", null);
            }
            String hash = new CifradorDeContrasenas(CifradorDeContrasenas.ITERACIONES_RECOMENDADAS).cifrar(contrasena);
            new RepositorioUsuariosEnBd(bd).guardar(new Usuario(0, "admin", "Administración SIGSOP", correo,
                    Rol.ADMINISTRADOR, hash, true));
        }
    }

    /**
     * Copia la base a archivos TSV con el formato de la versión 1.0.1, para volver a ella.
     *
     * @param configuracion configuración
     * @param destino       directorio de los archivos TSV
     * @return filas escritas
     */
    public static int exportar(Configuracion configuracion, Path destino) {
        try (BaseDeDatos bd = abrir(configuracion)) {
            if (!tieneDatos(bd)) {
                throw new ErrorDePersistencia("La base de datos está vacía: no hay nada que exportar.", null);
            }
            return MigradorTsv.exportar(bd, destino);
        }
    }

    /**
     * Indica si la base ya está en uso.
     *
     * @param bd base de datos
     * @return {@code true} si tiene al menos un usuario
     */
    public static boolean tieneDatos(BaseDeDatos bd) {
        return bd.buscar("SELECT COUNT(*) FROM usuarios", r -> r.getLong(1)).orElse(0L) > 0;
    }

    private static String recurso(String nombre) {
        try (InputStream entrada = PreparadorDeDatos.class.getResourceAsStream(nombre)) {
            if (entrada == null) {
                throw new IllegalStateException("Falta " + nombre + " en el JAR: vuelva a construir la aplicación.");
            }
            return new String(entrada.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new UncheckedIOException("No se pudo leer " + nombre, e);
        }
    }
}
