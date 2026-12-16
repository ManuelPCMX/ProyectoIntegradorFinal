package sigsop.web;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Asocia método y patrón de ruta (con parámetros {@code {nombre}}) a un manejador. */
public final class Enrutador {

    private record Ruta(String metodo, Pattern patron, List<String> nombres, Manejador manejador) { }

    /** Resultado de buscar una ruta. */
    record Coincidencia(Manejador manejador, Map<String, String> parametros, boolean metodoNoPermitido) { }

    private final List<Ruta> rutas = new ArrayList<>();

    /**
     * Registra una ruta.
     *
     * @param metodo    GET o POST
     * @param plantilla por ejemplo {@code /solicitudes/{folio}}
     * @param manejador manejador (normalmente ya decorado con filtros)
     * @return este enrutador
     */
    public Enrutador agregar(String metodo, String plantilla, Manejador manejador) {
        List<String> nombres = new ArrayList<>();
        Matcher m = Pattern.compile("\\{([a-zA-Z]+)}").matcher(plantilla);
        StringBuilder regex = new StringBuilder("^");
        int ultimo = 0;
        while (m.find()) {
            regex.append(Pattern.quote(plantilla.substring(ultimo, m.start()))).append("([^/]+)");
            nombres.add(m.group(1));
            ultimo = m.end();
        }
        regex.append(Pattern.quote(plantilla.substring(ultimo))).append('$');
        rutas.add(new Ruta(metodo, Pattern.compile(regex.toString()), nombres, manejador));
        return this;
    }

    /**
     * Busca la ruta de una petición.
     *
     * @param metodo método
     * @param ruta   ruta
     * @return coincidencia o {@code null} si no existe la ruta
     */
    Coincidencia buscar(String metodo, String ruta) {
        boolean existeConOtroMetodo = false;
        for (Ruta r : rutas) {
            Matcher m = r.patron().matcher(ruta);
            if (!m.matches()) {
                continue;
            }
            if (!r.metodo().equals(metodo)) {
                existeConOtroMetodo = true;
                continue;
            }
            Map<String, String> parametros = new LinkedHashMap<>();
            for (int i = 0; i < r.nombres().size(); i++) {
                parametros.put(r.nombres().get(i), m.group(i + 1));
            }
            return new Coincidencia(r.manejador(), parametros, false);
        }
        return existeConOtroMetodo ? new Coincidencia(null, Map.of(), true) : null;
    }
}
