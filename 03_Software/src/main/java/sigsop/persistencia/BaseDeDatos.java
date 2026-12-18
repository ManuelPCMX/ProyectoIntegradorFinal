package sigsop.persistencia;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ConcurrentLinkedDeque;
import java.util.function.Supplier;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Acceso a la base de datos relacional por JDBC. Reutiliza las conexiones, aplica las
 * transacciones y ejecuta las consultas con parámetros, sin unir texto del usuario.
 *
 * <p>Solo usa {@code java.sql}: para cambiar de motor se cambian la URL y el
 * controlador, no los repositorios.</p>
 */
public final class BaseDeDatos implements Transacciones, AutoCloseable {

    private static final Logger REGISTRO = Logger.getLogger(BaseDeDatos.class.getName());

    private final String url;
    private final String usuario;
    private final String contrasena;
    private final Deque<Connection> libres = new ConcurrentLinkedDeque<>();
    private final ThreadLocal<Connection> enTransaccion = new ThreadLocal<>();
    private volatile boolean cerrada;

    /**
     * Abre la base de datos y conserva una conexión.
     *
     * @param url        URL de JDBC
     * @param usuario    usuario de la base
     * @param contrasena contraseña de la base
     * @throws ErrorDePersistencia si no se puede abrir
     */
    public BaseDeDatos(String url, String usuario, String contrasena) {
        this.url = url;
        this.usuario = usuario;
        this.contrasena = contrasena;
        try {
            libres.push(conectar());
        } catch (SQLException e) {
            throw new ErrorDePersistencia("No se pudo abrir la base de datos. Compruebe que SIGSOP-Lab no esté ya en "
                    + "ejecución con los mismos datos y que bd.url, bd.usuario y bd.contrasena sean correctos. Detalle: "
                    + e.getMessage().lines().findFirst().orElse(""), e);
        }
    }

    /**
     * Convierte la fila actual de un resultado en un objeto.
     *
     * @param <T> tipo del objeto
     */
    @FunctionalInterface
    public interface Mapeo<T> {
        /**
         * Lee la fila actual.
         *
         * @param fila resultado colocado en la fila
         * @return objeto
         * @throws SQLException si falta una columna o su tipo no corresponde
         */
        T leer(ResultSet fila) throws SQLException;
    }

    @FunctionalInterface
    private interface Operacion<T> {
        T ejecutar(Connection conexion) throws SQLException;
    }

    /**
     * Ejecuta una consulta.
     *
     * @param <T>        tipo de cada elemento
     * @param sql        consulta con {@code ?} por parámetro
     * @param mapeo      conversión de cada fila
     * @param parametros valores en orden
     * @return elementos encontrados
     */
    public <T> List<T> consultar(String sql, Mapeo<T> mapeo, Object... parametros) {
        return conConexion(sql, c -> {
            try (PreparedStatement s = c.prepareStatement(sql)) {
                asignar(s, parametros);
                try (ResultSet r = s.executeQuery()) {
                    List<T> lista = new ArrayList<>();
                    while (r.next()) {
                        lista.add(leer(mapeo, r));
                    }
                    return lista;
                }
            }
        });
    }

    /**
     * Ejecuta una consulta que devuelve una fila como máximo.
     *
     * @param <T>        tipo del elemento
     * @param sql        consulta con {@code ?} por parámetro
     * @param mapeo      conversión de la fila
     * @param parametros valores en orden
     * @return el elemento, si existe
     */
    public <T> Optional<T> buscar(String sql, Mapeo<T> mapeo, Object... parametros) {
        return consultar(sql, mapeo, parametros).stream().findFirst();
    }

    /**
     * Inserta, actualiza o borra filas.
     *
     * @param sql        instrucción con {@code ?} por parámetro
     * @param parametros valores en orden
     * @return filas afectadas
     */
    public int actualizar(String sql, Object... parametros) {
        return conConexion(sql, c -> {
            try (PreparedStatement s = c.prepareStatement(sql)) {
                asignar(s, parametros);
                return s.executeUpdate();
            }
        });
    }

    /**
     * Inserta una fila y devuelve el identificador que asignó la base.
     *
     * @param sql        instrucción INSERT con {@code ?} por parámetro
     * @param parametros valores en orden
     * @return valor de la columna {@code id}
     */
    public long insertar(String sql, Object... parametros) {
        return conConexion(sql, c -> {
            try (PreparedStatement s = c.prepareStatement(sql, new String[] {"id"})) {
                asignar(s, parametros);
                s.executeUpdate();
                try (ResultSet claves = s.getGeneratedKeys()) {
                    claves.next();
                    return claves.getLong(1);
                }
            }
        });
    }

    /**
     * Ejecuta un archivo SQL. Cada instrucción termina en una línea acabada en punto y coma.
     *
     * @param guion contenido del archivo
     */
    public void ejecutarGuion(String guion) {
        StringBuilder instruccion = new StringBuilder();
        for (String linea : guion.split("\\R")) {
            if (linea.isBlank() || linea.strip().startsWith("--")) {
                continue;
            }
            instruccion.append(linea).append('\n');
            if (linea.stripTrailing().endsWith(";")) {
                String sql = instruccion.substring(0, instruccion.lastIndexOf(";"));
                instruccion.setLength(0);
                conConexion(sql, c -> {
                    try (Statement s = c.createStatement()) {
                        return s.execute(sql);
                    }
                });
            }
        }
    }

    @Override
    public <T> T ejecutar(Supplier<T> trabajo) {
        if (enTransaccion.get() != null) {
            return trabajo.get();
        }
        Connection c = null;
        boolean completa = false;
        try {
            c = tomar();
            c.setAutoCommit(false);
            enTransaccion.set(c);
            T resultado = trabajo.get();
            c.commit();
            c.setAutoCommit(true);
            completa = true;
            return resultado;
        } catch (SQLException e) {
            throw new ErrorDePersistencia("No se pudo completar la transacción", e);
        } finally {
            enTransaccion.remove();
            if (completa) {
                devolver(c);
            } else {
                descartar(c);
            }
        }
    }

    /** Cierra las conexiones. Al cerrar la última, la base termina de escribir en disco. */
    @Override
    public void close() {
        cerrada = true;
        for (Connection c = libres.poll(); c != null; c = libres.poll()) {
            cerrar(c);
        }
    }

    private <T> T conConexion(String sql, Operacion<T> operacion) {
        Connection actual = enTransaccion.get();
        Connection c = actual;
        boolean completa = false;
        try {
            if (c == null) {
                c = tomar();
            }
            T resultado = operacion.ejecutar(c);
            completa = true;
            return resultado;
        } catch (SQLException e) {
            throw new ErrorDePersistencia("Falló una operación en la base de datos: " + sql.strip(), e);
        } finally {
            if (actual == null && completa) {
                devolver(c);
            } else if (actual == null) {
                descartar(c);
            }
        }
    }

    private static <T> T leer(Mapeo<T> mapeo, ResultSet fila) throws SQLException {
        try {
            return mapeo.leer(fila);
        } catch (IllegalArgumentException e) {
            throw new ErrorDePersistencia("La base de datos contiene un valor no reconocido: " + e.getMessage(), e);
        }
    }

    private static void asignar(PreparedStatement s, Object... parametros) throws SQLException {
        for (int i = 0; i < parametros.length; i++) {
            Object valor = parametros[i];
            if (valor instanceof Enum<?> e) {
                valor = e.name();
            } else if (valor instanceof LocalDateTime f) {
                valor = f.truncatedTo(ChronoUnit.MICROS);
            }
            s.setObject(i + 1, valor);
        }
    }

    private Connection conectar() throws SQLException {
        return DriverManager.getConnection(url, usuario, contrasena);
    }

    private Connection tomar() throws SQLException {
        if (cerrada) {
            throw new SQLException("La base de datos ya se cerró");
        }
        Connection c = libres.poll();
        return c != null ? c : conectar();
    }

    private void devolver(Connection c) {
        libres.push(c);
        if (cerrada) {
            close();
        }
    }

    /** Deshace lo pendiente y cierra una conexión cuyo trabajo no terminó bien. */
    private static void descartar(Connection c) {
        if (c == null) {
            return;
        }
        try {
            if (!c.getAutoCommit()) {
                c.rollback();
            }
        } catch (SQLException e) {
            REGISTRO.log(Level.WARNING, "No se pudo deshacer la transacción; el motor lo hará al cerrar la conexión", e);
        }
        cerrar(c);
    }

    private static void cerrar(Connection c) {
        try {
            c.close();
        } catch (SQLException e) {
            REGISTRO.log(Level.WARNING, "No se pudo cerrar una conexión", e);
        }
    }
}
