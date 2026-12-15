package sigsop.pruebas;

import java.io.IOException;
import java.net.CookieManager;
import java.net.CookiePolicy;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * Cliente HTTP de pruebas que se comporta como un navegador: conserva cookies, no
 * sigue redirecciones (para verificarlas) y agrega el token CSRF a los formularios.
 */
final class Navegador {

    private static final Pattern CSRF = Pattern.compile("name=\"_csrf\" value=\"([^\"]+)\"");

    private final String base;
    private final CookieManager cookies = new CookieManager(null, CookiePolicy.ACCEPT_ALL);
    private final HttpClient cliente;
    private String csrf;

    Navegador(int puerto) {
        this.base = "http://127.0.0.1:" + puerto;
        this.cliente = HttpClient.newBuilder().cookieHandler(cookies).followRedirects(HttpClient.Redirect.NEVER)
                .connectTimeout(Duration.ofSeconds(5)).build();
    }

    HttpResponse<String> get(String ruta) throws IOException, InterruptedException {
        HttpResponse<String> r = cliente.send(HttpRequest.newBuilder(URI.create(base + ruta)).GET().build(),
                HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
        recordarCsrf(r.body());
        return r;
    }

    /** Envía un formulario agregando el token CSRF conocido. */
    HttpResponse<String> post(String ruta, Map<String, String> campos) throws IOException, InterruptedException {
        Map<String, String> conToken = new LinkedHashMap<>(campos);
        if (csrf != null && !conToken.containsKey("_csrf")) {
            conToken.put("_csrf", csrf);
        }
        return postCrudo(ruta, codificar(conToken));
    }

    /** Envía un cuerpo tal cual (sin token CSRF automático). */
    HttpResponse<String> postCrudo(String ruta, String cuerpo) throws IOException, InterruptedException {
        HttpResponse<String> r = cliente.send(HttpRequest.newBuilder(URI.create(base + ruta))
                .header("Content-Type", "application/x-www-form-urlencoded")
                .POST(HttpRequest.BodyPublishers.ofString(cuerpo, StandardCharsets.UTF_8)).build(),
                HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
        recordarCsrf(r.body());
        return r;
    }

    /** Inicia sesión y deja preparado el token CSRF de la sesión autenticada. */
    HttpResponse<String> iniciarSesion(String usuario, String contrasena) throws IOException, InterruptedException {
        get("/login");
        HttpResponse<String> r = post("/login", Map.of("usuario", usuario, "contrasena", contrasena));
        if (r.statusCode() == 303) {
            get("/");
        }
        return r;
    }

    String cookieDeSesion() {
        return cookies.getCookieStore().getCookies().stream().filter(c -> c.getName().equals("SIGSOP_SESION"))
                .map(java.net.HttpCookie::getValue).findFirst().orElse(null);
    }

    String csrf() {
        return csrf;
    }

    private void recordarCsrf(String html) {
        Matcher m = CSRF.matcher(html == null ? "" : html);
        if (m.find()) {
            csrf = m.group(1);
        }
    }

    /**
     * Envía una petición HTTP escrita a mano (para casos que HttpClient no permite, como
     * una codificación por ciento inválida) y devuelve la línea de estado.
     */
    static String peticionCruda(int puerto, String lineaDePeticion) throws IOException {
        try (java.net.Socket s = new java.net.Socket("127.0.0.1", puerto)) {
            s.setSoTimeout(5000);
            s.getOutputStream().write((lineaDePeticion + "\r\nHost: 127.0.0.1\r\nConnection: close\r\n\r\n")
                    .getBytes(StandardCharsets.US_ASCII));
            String respuesta = new String(s.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
            int fin = respuesta.indexOf("\r\n");
            return fin < 0 ? respuesta : respuesta.substring(0, fin);
        }
    }

    static String codificar(Map<String, String> campos) {
        return campos.entrySet().stream().map(e -> URLEncoder.encode(e.getKey(), StandardCharsets.UTF_8) + "="
                + URLEncoder.encode(e.getValue() == null ? "" : e.getValue(), StandardCharsets.UTF_8)).collect(Collectors.joining("&"));
    }
}
