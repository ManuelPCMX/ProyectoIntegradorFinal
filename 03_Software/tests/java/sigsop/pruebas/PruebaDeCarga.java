package sigsop.pruebas;

import java.io.IOException;
import java.net.http.HttpResponse;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Clock;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.logging.Level;
import java.util.logging.Logger;
import sigsop.Aplicacion;
import sigsop.config.Configuracion;
import sigsop.web.ServidorWeb;

/**
 * CP-41 · Prueba de carga del RNF-01: con 50 usuarios concurrentes, el 95 % de las
 * operaciones de registro y consulta debe responder en 3 s o menos, sin errores.
 *
 * <p>Inicia el servidor real con persistencia en archivos. Cada usuario tiene su
 * propia sesión y repite sin pausas: registrar una solicitud, ver la lista y abrir el
 * detalle. El inicio de sesión se mide aparte porque PBKDF2 es costoso a propósito.</p>
 */
public final class PruebaDeCarga {

    private static final String[] CUENTAS = {"docente1", "alumno1", "docente2"};

    private PruebaDeCarga() {
    }

    private record Medida(String operacion, long micros, boolean correcta) {
    }

    /**
     * Ejecuta la prueba; termina con código 1 si no se cumple el RNF-01.
     *
     * @param argumentos usuarios, ciclos por usuario y límite del p95 en ms (50 10 3000)
     * @throws Exception si el servidor no inicia
     */
    public static void main(String[] argumentos) throws Exception {
        int usuarios = argumentos.length > 0 ? Integer.parseInt(argumentos[0]) : 50;
        int ciclos = argumentos.length > 1 ? Integer.parseInt(argumentos[1]) : 10;
        long limiteMs = argumentos.length > 2 ? Long.parseLong(argumentos[2]) : 3_000;
        Logger.getLogger("").setLevel(Level.WARNING);

        Path datos = Files.createTempDirectory("sigsop-carga");
        ServidorWeb servidor = Aplicacion.iniciar(Configuracion.de(Map.of("servidor.puerto", "0",
                "datos.directorio", datos.toString(), "persistencia.tipo", "archivo", "datos.semilla", "true")),
                Clock.systemDefaultZone());
        List<Medida> medidas = new ArrayList<>();
        long duracionMs;
        ExecutorService hilos = Executors.newFixedThreadPool(usuarios);
        try {
            CountDownLatch listos = new CountDownLatch(usuarios);
            CountDownLatch salida = new CountDownLatch(1);
            List<Future<List<Medida>>> tareas = new ArrayList<>();
            for (int i = 0; i < usuarios; i++) {
                int numero = i;
                tareas.add(hilos.submit(() -> usuario(servidor.puerto(), numero, ciclos, listos, salida)));
            }
            listos.await();
            long inicio = System.nanoTime();
            salida.countDown();
            for (Future<List<Medida>> t : tareas) {
                medidas.addAll(t.get());
            }
            duracionMs = (System.nanoTime() - inicio) / 1_000_000;
        } finally {
            hilos.shutdownNow();
            servidor.detener();
        }
        System.exit(informar(medidas, usuarios, ciclos, duracionMs, limiteMs) ? 0 : 1);
    }

    private static List<Medida> usuario(int puerto, int numero, int ciclos, CountDownLatch listos, CountDownLatch salida)
            throws Exception {
        List<Medida> medidas = new ArrayList<>();
        Navegador n = new Navegador(puerto);
        long t = System.nanoTime();
        boolean entro;
        try {
            entro = n.iniciarSesion(CUENTAS[numero % CUENTAS.length], "Usuario2026").statusCode() == 303;
        } finally {
            listos.countDown();
        }
        medidas.add(new Medida("inicio de sesión", (System.nanoTime() - t) / 1_000, entro));
        salida.await();
        for (int c = 0; c < ciclos; c++) {
            Map<String, String> datos = Map.of("laboratorio", "1", "equipo", "1", "tipoFalla", "4", "impacto", "no",
                    "decision", "distinta", "descripcion", "Carga: usuario " + numero + ", ciclo " + c + ".");
            t = System.nanoTime();
            HttpResponse<String> alta = n.post("/solicitudes", datos);
            medidas.add(new Medida("registro", (System.nanoTime() - t) / 1_000, alta.statusCode() == 303));
            medidas.add(consulta(n, "lista", "/solicitudes"));
            medidas.add(consulta(n, "detalle", alta.headers().firstValue("Location").orElse("/sin-folio")));
        }
        return medidas;
    }

    private static Medida consulta(Navegador n, String nombre, String ruta) throws IOException, InterruptedException {
        long t = System.nanoTime();
        int estado = n.get(ruta).statusCode();
        return new Medida(nombre, (System.nanoTime() - t) / 1_000, estado == 200);
    }

    private static boolean informar(List<Medida> medidas, int usuarios, int ciclos, long duracionMs, long limiteMs) {
        List<Medida> evaluadas = medidas.stream().filter(m -> !m.operacion().equals("inicio de sesión")).toList();
        System.out.printf(Locale.ROOT, "CP-41 · Prueba de carga RNF-01: %d usuarios concurrentes, %d ciclos cada uno%n", usuarios, ciclos);
        System.out.printf(Locale.ROOT, "Entorno: Java %s, %s, %d procesadores%n%n", Runtime.version(),
                System.getProperty("os.name"), Runtime.getRuntime().availableProcessors());
        System.out.printf("%-18s %8s %8s %10s %10s %10s%n", "operación", "total", "errores", "p50 (ms)", "p95 (ms)", "máx (ms)");
        for (String op : new String[] {"inicio de sesión", "registro", "lista", "detalle"}) {
            fila(op, medidas.stream().filter(m -> m.operacion().equals(op)).toList());
        }
        fila("registro+consulta", evaluadas);
        double p95 = percentil(evaluadas, 95);
        long errores = medidas.stream().filter(m -> !m.correcta()).count();
        boolean cumple = p95 <= limiteMs && errores == 0;
        System.out.printf(Locale.ROOT, "%nDuración: %.1f s · %.0f operaciones/s%n", duracionMs / 1000.0,
                evaluadas.size() * 1000.0 / Math.max(1, duracionMs));
        System.out.printf(Locale.ROOT, "Criterio: p95 de registro y consulta <= %d ms y 0 errores -> p95 = %.0f ms, errores = %d -> %s%n",
                limiteMs, p95, errores, cumple ? "CUMPLE" : "NO CUMPLE");
        return cumple;
    }

    private static void fila(String nombre, List<Medida> m) {
        System.out.printf(Locale.ROOT, "%-18s %8d %8d %10.1f %10.1f %10.1f%n", nombre, m.size(),
                m.stream().filter(x -> !x.correcta()).count(), percentil(m, 50), percentil(m, 95), percentil(m, 100));
    }

    /** Percentil por rango más cercano, en milisegundos. */
    private static double percentil(List<Medida> medidas, int p) {
        List<Long> orden = new ArrayList<>(medidas.stream().map(Medida::micros).toList());
        Collections.sort(orden);
        int indice = (int) Math.ceil(p / 100.0 * orden.size()) - 1;
        return orden.get(Math.max(0, indice)) / 1000.0;
    }
}
