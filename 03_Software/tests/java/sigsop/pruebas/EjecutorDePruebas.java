package sigsop.pruebas;

/**
 * Ejecuta todas las pruebas automatizadas de SIGSOP-Lab y devuelve código de
 * salida 1 si alguna falla, para que el pipeline CI/CD bloquee la liberación.
 */
public final class EjecutorDePruebas {

    private EjecutorDePruebas() {
    }

    /**
     * Ejecuta todos los grupos de pruebas.
     *
     * @param argumentos no se usan
     */
    public static void main(String[] argumentos) {
        Verificador v = new Verificador();
        PruebasDeSolicitudes.ejecutar(v);
        PruebasDeCicloDeVida.ejecutar(v);
        PruebasDeReglasYReportes.ejecutar(v);
        PruebasDeAdministracion.ejecutar(v);
        PruebasDeSeguridad.ejecutar(v);
        PruebasDePersistencia.ejecutar(v);
        PruebasDeConfiguracion.ejecutar(v);
        PruebasWeb.ejecutar(v);
        PruebasDeCompaneros.ejecutar(v);
        System.exit(v.finalizar() ? 0 : 1);
    }
}
