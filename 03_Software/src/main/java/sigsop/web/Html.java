package sigsop.web;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Map;

/** Utilidades para generar HTML seguro: todo texto variable pasa por {@link #e(Object)}. */
public final class Html {

    private static final DateTimeFormatter FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private Html() {
    }

    /**
     * Escapa un valor para insertarlo en HTML o en un atributo (previene XSS).
     *
     * @param valor valor (puede ser {@code null})
     * @return texto escapado
     */
    public static String e(Object valor) {
        if (valor == null) {
            return "";
        }
        String texto = valor.toString();
        StringBuilder r = new StringBuilder(texto.length() + 16);
        for (int i = 0; i < texto.length(); i++) {
            char c = texto.charAt(i);
            switch (c) {
                case '&' -> r.append("&amp;");
                case '<' -> r.append("&lt;");
                case '>' -> r.append("&gt;");
                case '"' -> r.append("&quot;");
                case '\'' -> r.append("&#39;");
                default -> r.append(c);
            }
        }
        return r.toString();
    }

    /**
     * @param fecha fecha y hora
     * @return «dd/MM/aaaa HH:mm» o «—»
     */
    public static String fecha(LocalDateTime fecha) {
        return fecha == null ? "—" : FECHA.format(fecha);
    }

    /**
     * Opción de un select.
     *
     * @param valor       valor
     * @param texto       texto visible
     * @param seleccionado valor actual
     * @return HTML de la opción
     */
    public static String opcion(Object valor, String texto, String seleccionado) {
        String v = String.valueOf(valor);
        return "<option value=\"" + e(v) + "\"" + (v.equals(seleccionado) ? " selected" : "") + ">" + e(texto) + "</option>";
    }

    /**
     * Campo oculto con el token CSRF de la sesión.
     *
     * @param p petición
     * @return HTML
     */
    public static String csrf(Peticion p) {
        return p.sesion() == null ? "" : "<input type=\"hidden\" name=\"_csrf\" value=\"" + e(p.sesion().tokenCsrf()) + "\">";
    }

    /**
     * Mensaje de error de un campo.
     *
     * @param errores errores por campo
     * @param campo   campo
     * @return HTML o cadena vacía
     */
    public static String error(Map<String, String> errores, String campo) {
        String m = errores == null ? null : errores.get(campo);
        return m == null ? "" : "<p class=\"error-campo\" id=\"error-" + e(campo) + "\" role=\"alert\">" + e(m) + "</p>";
    }

    /**
     * Atributos de accesibilidad para un campo con error.
     *
     * @param errores errores por campo
     * @param campo   campo
     * @return atributos o cadena vacía
     */
    public static String invalido(Map<String, String> errores, String campo) {
        return errores != null && errores.containsKey(campo)
                ? " aria-invalid=\"true\" aria-describedby=\"error-" + e(campo) + "\"" : "";
    }
}
