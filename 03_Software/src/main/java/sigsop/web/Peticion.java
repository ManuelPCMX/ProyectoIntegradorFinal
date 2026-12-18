package sigsop.web;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import sigsop.dominio.Usuario;

/**
 * Petición HTTP ya interpretada: método, ruta, parámetros de consulta y de
 * formulario (UTF-8), cookies, parámetros de ruta, sesión y usuario autenticado.
 */
public final class Peticion {

    /** Tamaño máximo del cuerpo de un formulario (64 KiB). */
    public static final int CUERPO_MAXIMO = 64 * 1024;

    private final String metodo;
    private final String ruta;
    private final Map<String, String> consulta;
    private final Map<String, String> formulario;
    private final Map<String, String> cookies;
    private final List<String> cookiesNuevas = new ArrayList<>();
    private Map<String, String> parametrosRuta = Map.of();
    private Sesion sesion;
    private Usuario usuario;

    /**
     * Crea la petición.
     *
     * @param metodo     método HTTP
     * @param ruta       ruta sin consulta
     * @param consulta   parámetros de la URL
     * @param formulario parámetros del cuerpo
     * @param cookies    cookies recibidas
     */
    public Peticion(String metodo, String ruta, Map<String, String> consulta, Map<String, String> formulario,
                    Map<String, String> cookies) {
        this.metodo = metodo;
        this.ruta = ruta;
        this.consulta = consulta;
        this.formulario = formulario;
        this.cookies = cookies;
    }

    /**
     * Lee un cuerpo con límite de tamaño.
     *
     * @param entrada flujo del cuerpo
     * @return texto UTF-8
     * @throws IOException          error de lectura
     * @throws CuerpoDemasiadoGrande si supera {@link #CUERPO_MAXIMO}
     */
    static String leerCuerpo(InputStream entrada) throws IOException {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        byte[] bloque = new byte[8192];
        int leidos;
        while ((leidos = entrada.read(bloque)) != -1) {
            bytes.write(bloque, 0, leidos);
            if (bytes.size() > CUERPO_MAXIMO) {
                throw new CuerpoDemasiadoGrande();
            }
        }
        return bytes.toString(StandardCharsets.UTF_8);
    }

    /**
     * Interpreta una cadena {@code a=1&b=2} codificada como URL.
     *
     * @param texto cadena (puede ser {@code null})
     * @return parámetros (el primer valor de cada nombre)
     */
    static Map<String, String> decodificar(String texto) {
        Map<String, String> valores = new LinkedHashMap<>();
        if (texto == null || texto.isEmpty()) {
            return valores;
        }
        for (String par : texto.split("&")) {
            if (par.isEmpty()) {
                continue;
            }
            int igual = par.indexOf('=');
            try {
                String nombre = URLDecoder.decode(igual < 0 ? par : par.substring(0, igual), StandardCharsets.UTF_8);
                String valor = igual < 0 ? "" : URLDecoder.decode(par.substring(igual + 1), StandardCharsets.UTF_8);
                valores.putIfAbsent(nombre, valor);
            } catch (IllegalArgumentException e) {
                throw new MalFormada(e);
            }
        }
        return valores;
    }

    /**
     * Interpreta la cabecera Cookie.
     *
     * @param cabeceras valores de la cabecera Cookie
     * @return cookies
     */
    static Map<String, String> cookies(List<String> cabeceras) {
        Map<String, String> cookies = new HashMap<>();
        if (cabeceras == null) {
            return cookies;
        }
        for (String cabecera : cabeceras) {
            for (String parte : cabecera.split(";")) {
                int igual = parte.indexOf('=');
                if (igual > 0) {
                    cookies.putIfAbsent(parte.substring(0, igual).trim(), parte.substring(igual + 1).trim());
                }
            }
        }
        return cookies;
    }

    /** @return método HTTP */
    public String metodo() { return metodo; }
    /** @return ruta */
    public String ruta() { return ruta; }

    /**
     * @param nombre parámetro de la URL
     * @return valor o {@code null}
     */
    public String consulta(String nombre) { return consulta.get(nombre); }

    /** @return parámetros de la URL */
    public Map<String, String> consulta() { return Collections.unmodifiableMap(consulta); }

    /**
     * @param nombre campo del formulario
     * @return valor o {@code null}
     */
    public String campo(String nombre) { return formulario.get(nombre); }

    /** @return campos del formulario */
    public Map<String, String> formulario() { return Collections.unmodifiableMap(formulario); }

    /**
     * @param nombre nombre de la cookie
     * @return valor o {@code null}
     */
    public String cookie(String nombre) { return cookies.get(nombre); }

    /**
     * @param nombre parámetro de ruta, por ejemplo «folio»
     * @return valor
     */
    public String parametro(String nombre) { return parametrosRuta.get(nombre); }

    void parametrosRuta(Map<String, String> parametros) { this.parametrosRuta = parametros; }

    /** @return sesión actual o {@code null} */
    public Sesion sesion() { return sesion; }

    /** @param sesion sesión actual */
    public void sesion(Sesion sesion) { this.sesion = sesion; }

    /** @return usuario autenticado o {@code null} */
    public Usuario usuario() { return usuario; }

    void usuario(Usuario usuario) { this.usuario = usuario; }

    /**
     * Programa una cookie para la respuesta.
     *
     * @param setCookie valor completo de la cabecera Set-Cookie
     */
    public void agregarCookie(String setCookie) { cookiesNuevas.add(setCookie); }

    /** @return cookies a enviar */
    List<String> cookiesNuevas() { return cookiesNuevas; }

    /** La dirección o el formulario no se pueden decodificar (por ejemplo, {@code %zz}). */
    static final class MalFormada extends RuntimeException {
        private static final long serialVersionUID = 1L;

        MalFormada(Throwable causa) {
            super("La dirección o el formulario contienen datos mal formados.", causa);
        }
    }

    /** El cuerpo supera el tamaño permitido (HTTP 413). */
    static final class CuerpoDemasiadoGrande extends RuntimeException {
        private static final long serialVersionUID = 1L;

        CuerpoDemasiadoGrande() {
            super("El contenido enviado supera " + (CUERPO_MAXIMO / 1024) + " KiB.");
        }
    }
}
