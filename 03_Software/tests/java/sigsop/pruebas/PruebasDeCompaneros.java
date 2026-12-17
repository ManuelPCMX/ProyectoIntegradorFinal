package sigsop.pruebas;

/**
 * Espacio reservado para las pruebas que agreguen los compañeros (issue #37).
 *
 * <p>Cómo agregar una prueba:</p>
 * <ol>
 *   <li>Use un identificador nuevo desde CP-60 y revise que nadie lo haya tomado.</li>
 *   <li>Escriba {@code v.prueba("CP-60", "Qué comprueba (RF-NN)", () -> { ... });}
 *       dentro de {@link #ejecutar(Verificador)}, después de {@code v.grupo}.</li>
 *   <li>Arme los datos con {@code new Escenario()} y compruebe con
 *       {@code Verificador.sonIguales}, {@code contiene} o {@code lanza}.
 *       {@code PruebasDeReglasYReportes} tiene ejemplos.</li>
 *   <li>Ejecute {@code ./scripts/probar.sh} y anote su aportación en COLABORADORES.md.</li>
 * </ol>
 */
final class PruebasDeCompaneros {

    private PruebasDeCompaneros() {
    }

    static void ejecutar(Verificador v) {
        v.grupo("Pruebas de compañeros", "Funcional");
        // Agregue aquí su prueba.
    }
}
