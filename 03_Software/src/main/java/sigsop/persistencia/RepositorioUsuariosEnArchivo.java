package sigsop.persistencia;

import static sigsop.persistencia.Celdas.aBooleano;
import static sigsop.persistencia.Celdas.aEntero;
import static sigsop.persistencia.Celdas.aEnum;
import static sigsop.persistencia.Celdas.aFecha;
import static sigsop.persistencia.Celdas.aLong;
import static sigsop.persistencia.Celdas.booleano;
import static sigsop.persistencia.Celdas.texto;

import java.nio.file.Path;
import java.util.List;
import sigsop.dominio.Rol;
import sigsop.dominio.Usuario;

/**
 * Repositorio de usuarios persistido en {@code usuarios.tsv}. Mantiene los datos en
 * memoria (lecturas rápidas) y reescribe la tabla en cada cambio (escritura inmediata).
 */
public final class RepositorioUsuariosEnArchivo extends RepositorioUsuariosEnMemoria {

    /** Columnas de la tabla (modelo físico). */
    static final String[] COLUMNAS = {"id", "usuario", "nombre", "correo", "rol", "hash_contrasena", "activo",
        "intentos_fallidos", "bloqueado_hasta"};

    private final ArchivoTabular tabla;

    /**
     * Abre la tabla y carga sus filas.
     *
     * @param directorio directorio de datos
     */
    public RepositorioUsuariosEnArchivo(Path directorio) {
        this.tabla = new ArchivoTabular(directorio.resolve("usuarios.tsv"), COLUMNAS);
        for (String[] f : tabla.leer()) {
            Usuario u = new Usuario(aLong(f[0]), f[1], f[2], f[3], aEnum(Rol.class, f[4]), f[5], aBooleano(f[6]));
            u.setIntentosFallidos(aEntero(f[7]));
            u.setBloqueadoHasta(aFecha(f[8]));
            super.guardar(u);
        }
    }

    @Override
    public synchronized Usuario guardar(Usuario usuario) {
        Usuario guardado = super.guardar(usuario);
        List<String[]> filas = listar().stream().map(u -> new String[] {
            texto(u.getId()), u.getNombreUsuario(), u.getNombreCompleto(), u.getCorreo(), u.getRol().name(),
            u.getHashContrasena(), booleano(u.isActivo()), texto(u.getIntentosFallidos()), texto(u.getBloqueadoHasta())
        }).toList();
        tabla.escribir(filas);
        return guardado;
    }
}
