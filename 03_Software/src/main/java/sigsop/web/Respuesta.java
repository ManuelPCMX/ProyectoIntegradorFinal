package sigsop.web;

import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;

/** Respuesta HTTP inmutable producida por un manejador. */
public final class Respuesta {

    private final int estado;
    private final String tipo;
    private final byte[] cuerpo;
    private final Map<String, String> cabeceras;

    private Respuesta(int estado, String tipo, byte[] cuerpo, Map<String, String> cabeceras) {
        this.estado = estado;
        this.tipo = tipo;
        this.cuerpo = cuerpo;
        this.cabeceras = cabeceras;
    }

    /**
     * Página HTML.
     *
     * @param estado código HTTP
     * @param html   documento
     * @return respuesta
     */
    public static Respuesta html(int estado, String html) {
        return new Respuesta(estado, "text/html; charset=utf-8", html.getBytes(StandardCharsets.UTF_8), new LinkedHashMap<>());
    }

    /**
     * Página HTML con estado 200.
     *
     * @param html documento
     * @return respuesta
     */
    public static Respuesta html(String html) {
        return html(200, html);
    }

    /**
     * Indica si un destino es una ruta de este mismo sitio. Rechaza «//sitio» y
     * «/\sitio» (los navegadores tratan la barra invertida como «/») y los
     * caracteres de control, que el navegador descarta al interpretar la URL.
     *
     * @param destino destino propuesto (puede ser {@code null})
     * @return {@code true} si es seguro redirigir a él
     */
    public static boolean esRutaLocal(String destino) {
        return destino != null && destino.startsWith("/") && !destino.startsWith("//")
                && destino.chars().noneMatch(c -> c == '\\' || Character.isISOControl(c));
    }

    /**
     * Redirección «303 See Other» (patrón Post/Redirect/Get).
     *
     * @param destino ruta local
     * @return respuesta
     */
    public static Respuesta redirigir(String destino) {
        if (!esRutaLocal(destino)) {
            throw new IllegalArgumentException("Solo se permiten redirecciones locales");
        }
        Map<String, String> cabeceras = new LinkedHashMap<>();
        cabeceras.put("Location", destino);
        return new Respuesta(303, "text/plain; charset=utf-8", new byte[0], cabeceras);
    }

    /**
     * Contenido arbitrario.
     *
     * @param estado código HTTP
     * @param tipo   tipo MIME
     * @param cuerpo bytes
     * @return respuesta
     */
    public static Respuesta contenido(int estado, String tipo, byte[] cuerpo) {
        return new Respuesta(estado, tipo, cuerpo.clone(), new LinkedHashMap<>());
    }

    /**
     * Archivo descargable.
     *
     * @param nombre    nombre sugerido
     * @param tipo      tipo MIME
     * @param contenido texto
     * @return respuesta
     */
    public static Respuesta descarga(String nombre, String tipo, String contenido) {
        Respuesta r = contenido(200, tipo, contenido.getBytes(StandardCharsets.UTF_8));
        r.cabeceras.put("Content-Disposition", "attachment; filename=\"" + nombre.replaceAll("[^A-Za-z0-9._-]", "_") + "\"");
        return r;
    }

    /**
     * Devuelve una copia con una cabecera adicional.
     *
     * @param nombre nombre
     * @param valor  valor
     * @return nueva respuesta
     */
    public Respuesta conCabecera(String nombre, String valor) {
        Map<String, String> copia = new LinkedHashMap<>(cabeceras);
        copia.put(nombre, valor);
        return new Respuesta(estado, tipo, cuerpo, copia);
    }

    /** @return código HTTP */
    public int estado() { return estado; }
    /** @return tipo MIME */
    public String tipo() { return tipo; }
    /** @return cuerpo */
    public byte[] cuerpo() { return cuerpo.clone(); }
    /** @return cabeceras adicionales */
    public Map<String, String> cabeceras() { return Map.copyOf(cabeceras); }
}
