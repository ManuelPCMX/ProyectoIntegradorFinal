package sigsop.pruebas;

import static sigsop.pruebas.Verificador.esVerdadero;
import static sigsop.pruebas.Verificador.lanza;
import static sigsop.pruebas.Verificador.sonIguales;

import java.io.IOException;
import java.net.http.HttpResponse;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.logging.Level;
import java.util.logging.Logger;
import sigsop.Aplicacion;
import sigsop.config.Configuracion;
import sigsop.config.Contenedor;
import sigsop.config.PreparadorDeDatos;
import sigsop.dominio.EstadoSolicitud;
import sigsop.dominio.EventoHistorial;
import sigsop.dominio.Laboratorio;
import sigsop.dominio.Prioridad;
import sigsop.dominio.Rol;
import sigsop.dominio.Solicitud;
import sigsop.dominio.TipoEvento;
import sigsop.dominio.TipoFalla;
import sigsop.dominio.Usuario;
import sigsop.persistencia.BaseDeDatos;
import sigsop.persistencia.ErrorDePersistencia;
import sigsop.persistencia.FabricaDeRepositorios;
import sigsop.persistencia.MigradorTsv;
import sigsop.persistencia.RepositorioSolicitudesEnBd;
import sigsop.persistencia.RepositorioUsuariosEnBd;
import sigsop.servicios.DatosNuevaSolicitud;
import sigsop.web.ServidorWeb;

/** Pruebas de la base de datos, de los datos de demostración y de la migración desde la versión 1.0.1. */
final class PruebasDePersistencia {

    /** Datos TSV tal como los deja la versión 1.0.1. */
    private static final Path DATOS_1_0_1 = Path.of("tests", "recursos", "datos-1.0.1");

    private PruebasDePersistencia() {
    }

    static void ejecutar(Verificador v) {
        Logger.getLogger("sigsop").setLevel(Level.WARNING);
        v.grupo("Persistencia en base de datos", "Integración");

        v.prueba("CP-26", "Los datos se recuperan tras reiniciar; tabuladores, saltos de línea y tildes se conservan", () -> {
            Path dir = Files.createTempDirectory("sigsop-datos");
            Configuracion config = configuracion(dir, false);
            RelojAjustable reloj = new RelojAjustable(LocalDateTime.of(2026, 12, 7, 9, 0));
            String descripcion = "Línea 1\tcon tabulador\nLínea 2 con \\ barra y 'comillas'; DROP TABLE usuarios";
            String folio;
            Usuario admin;
            Laboratorio lab;
            try (Contenedor c1 = new Contenedor(config, reloj)) {
                admin = c1.repositorios().usuarios().guardar(new Usuario(0, "admin", "Admin", "a@l.local",
                        Rol.ADMINISTRADOR, "pbkdf2-sha256$1000$x$y", true));
                lab = c1.catalogos().agregarLaboratorio(admin, "Laboratorio Ñandú", "Edificio «A»");
                TipoFalla tipo = c1.catalogos().agregarTipo(admin, "No enciende");
                Usuario coord = c1.repositorios().usuarios().guardar(new Usuario(0, "coord", "Coord", "c@l.local",
                        Rol.COORDINADOR, "h", true));
                Usuario tec = c1.repositorios().usuarios().guardar(new Usuario(0, "tec", "Tec", "t@l.local", Rol.TECNICO, "h", true));
                folio = c1.solicitudes().registrar(admin, new DatosNuevaSolicitud(String.valueOf(lab.getId()),
                        DatosNuevaSolicitud.SIN_EQUIPO, String.valueOf(tipo.getId()), descripcion, "no"), false).creada().getFolio();
                c1.solicitudes().asignar(coord, folio, tec.getId(), Prioridad.BAJA);
            }

            try (Contenedor c2 = new Contenedor(config, reloj)) {
                Solicitud recuperada = c2.repositorios().solicitudes().buscar(folio).orElseThrow();
                sonIguales(descripcion, recuperada.getDescripcion(), "descripción con caracteres especiales");
                sonIguales(EstadoSolicitud.ASIGNADA, recuperada.getEstado(), "estado");
                sonIguales(Prioridad.BAJA, recuperada.getPrioridad(), "prioridad");
                sonIguales(2, c2.repositorios().solicitudes().historial(folio).size(), "historial");
                sonIguales("Laboratorio Ñandú", c2.catalogos().nombreLaboratorio(lab.getId()), "texto con ñ y tildes");
                sonIguales(2, c2.repositorios().notificaciones().deUsuario(admin.getId()).size(), "notificaciones persistidas");
                sonIguales("SOL-2026-0002", c2.repositorios().solicitudes().siguienteFolio(2026), "el folio continúa tras reiniciar");
            }
            esVerdadero(Files.exists(dir.resolve("sigsop.mv.db")), "archivo de la base de datos");
            esVerdadero(Files.readString(dir.resolve("correos-salientes.txt")).contains("To: a@l.local"), "buzón de salida");
        });

        v.prueba("CP-27", "La solicitud y su historial se guardan en una transacción: si algo falla, no queda nada a medias", () -> {
            try (BaseDeDatos bd = PreparadorDeDatos.preparar(configuracion(Files.createTempDirectory("sigsop-tx"), true))) {
                RepositorioSolicitudesEnBd repo = new RepositorioSolicitudesEnBd(bd);
                LocalDateTime ahora = LocalDateTime.of(2026, 12, 15, 9, 0);
                Solicitud nueva = new Solicitud("SOL-2026-0099", 5, 1, null, 1, "Descripción de más de diez caracteres", false, ahora);
                lanza(ErrorDePersistencia.class, () -> bd.realizar(() -> {
                    repo.guardar(nueva);
                    esVerdadero(repo.buscar("SOL-2026-0099").isPresent(), "visible dentro de la transacción");
                    // El autor 999 no existe: la clave foránea rechaza el evento.
                    repo.agregarEvento(new EventoHistorial(0, "SOL-2026-0099", ahora, 999, TipoEvento.REGISTRO, null,
                            EstadoSolicitud.REGISTRADA, null));
                }));
                esVerdadero(repo.buscar("SOL-2026-0099").isEmpty(), "la solicitud se deshizo junto con el evento");
                bd.realizar(() -> repo.guardar(nueva));
                esVerdadero(repo.buscar("SOL-2026-0099").isPresent(), "la base sigue utilizable después del fallo");
            }
        });

        v.prueba("CP-28", "Los datos ficticios se cargan en una base vacía y nunca sobrescriben datos existentes", () -> {
            Path dir = Files.createTempDirectory("sigsop-semilla");
            try (Contenedor c = new Contenedor(configuracion(dir, true), Clock.systemDefaultZone())) {
                esVerdadero(c.repositorios().catalogos().laboratorios().size() >= 3, "laboratorios de demostración");
                sonIguales(5, c.repositorios().solicitudes().listar().size(), "solicitudes de demostración");
                Usuario u = c.repositorios().usuarios().buscarPorNombreUsuario("coordinacion").orElseThrow();
                c.repositorios().usuarios().modificar(u.getId(), m -> m.setNombreCompleto("Nombre cambiado"));
            }
            try (Contenedor c = new Contenedor(configuracion(dir, true), Clock.systemDefaultZone())) {
                sonIguales("Nombre cambiado", c.repositorios().usuarios().buscarPorNombreUsuario("coordinacion").orElseThrow()
                        .getNombreCompleto(), "el segundo inicio no vuelve a cargar");
                sonIguales(7, c.repositorios().usuarios().listar().size(), "sin usuarios duplicados");
            }
            FabricaDeRepositorios memoria = FabricaDeRepositorios.crear("memoria", () -> {
                throw new AssertionError("la persistencia en memoria no debe abrir la base");
            });
            sonIguales(0, memoria.usuarios().listar().size(), "la fábrica en memoria inicia vacía");
            lanza(IllegalArgumentException.class, () -> FabricaDeRepositorios.crear("otra", () -> null));
        });

        v.prueba("CP-64", "Los datos TSV de la versión 1.0.1 se copian a la base una sola vez y sin modificar los archivos", () -> {
            Path dir = copiaDeDatos101();
            try (Contenedor c = new Contenedor(configuracion(dir, true), Clock.systemDefaultZone())) {
                sonIguales(7, c.repositorios().usuarios().listar().size(), "usuarios");
                sonIguales(5, c.repositorios().solicitudes().listar().size(), "solicitudes");
                sonIguales("SOL-2026-0006", c.repositorios().solicitudes().siguienteFolio(2026), "siguiente folio");
                sonIguales(8L, c.repositorios().usuarios().guardar(new Usuario(0, "nuevo", "Nuevo", "n@l.local", Rol.TECNICO,
                        "h", true)).getId(), "los identificadores continúan");
            }
            try (Contenedor c = new Contenedor(configuracion(dir, true), Clock.systemDefaultZone())) {
                sonIguales(8, c.repositorios().usuarios().listar().size(), "el segundo inicio conserva lo capturado");
            }
            for (Path original : archivosDe(DATOS_1_0_1)) {
                sonIguales(Files.readString(original), Files.readString(dir.resolve(original.getFileName())),
                        original.getFileName() + " sin cambios");
            }
            Path danados = copiaDeDatos101();
            Path solicitudes = danados.resolve("solicitudes.tsv");
            Files.writeString(solicitudes, Files.readString(solicitudes).replace("CERRADA", "DESCONOCIDA"));
            ErrorDePersistencia e = lanza(ErrorDePersistencia.class, () -> PreparadorDeDatos.preparar(configuracion(danados, true)));
            esVerdadero(e.getMessage().contains("solicitudes.tsv"), "el error indica el archivo: " + e.getMessage());
            try (BaseDeDatos bd = PreparadorDeDatos.abrir(configuracion(danados, true))) {
                esVerdadero(!PreparadorDeDatos.tieneDatos(bd), "con un dato dañado no se copia nada");
            }
            Files.writeString(solicitudes, Files.readString(DATOS_1_0_1.resolve("solicitudes.tsv")).replaceFirst("\t5\t", "\tcinco\t"));
            e = lanza(ErrorDePersistencia.class, () -> PreparadorDeDatos.preparar(configuracion(danados, true)));
            esVerdadero(e.getMessage().contains("«cinco» no es un número"), "el error indica el valor: " + e.getMessage());
        });

        v.prueba("CP-65", "La base se exporta a los mismos archivos TSV de la 1.0.1 para poder volver a esa versión", () -> {
            Path salida = Files.createTempDirectory("sigsop-exportar");
            Configuracion config = configuracion(copiaDeDatos101(), true);
            PreparadorDeDatos.preparar(config).close();
            esVerdadero(PreparadorDeDatos.exportar(config, salida) > 0, "filas exportadas");
            List<Path> originales = archivosDe(DATOS_1_0_1);
            sonIguales(8, originales.size(), "tablas");
            for (Path original : originales) {
                sonIguales(Files.readString(original), Files.readString(salida.resolve(original.getFileName())),
                        original.getFileName().toString());
            }
            Configuracion vacia = configuracion(Files.createTempDirectory("sigsop-vacia"), false);
            lanza(ErrorDePersistencia.class, () -> PreparadorDeDatos.exportar(vacia, salida));
        });

        v.prueba("CP-66", "La base rechaza datos que incumplen las reglas de negocio aunque el programa los envíe", () -> {
            try (BaseDeDatos bd = PreparadorDeDatos.preparar(configuracion(Files.createTempDirectory("sigsop-reglas"), true))) {
                for (String sql : new String[] {
                    "UPDATE solicitudes SET estado = 'INVENTADO'",
                    "UPDATE solicitudes SET estado = 'ASIGNADA', tecnico_id = NULL",
                    "UPDATE solicitudes SET afecta_servicio = TRUE, prioridad = 'BAJA'",
                    "UPDATE solicitudes SET estado = 'CERRADA', tecnico_id = 3, solucion = NULL",
                    "UPDATE solicitudes SET laboratorio_id = 999",
                    "UPDATE usuarios SET rol = 'INVITADO'",
                    "UPDATE usuarios SET usuario = 'admin'",
                    "DELETE FROM usuarios"}) {
                    lanza(ErrorDePersistencia.class, () -> bd.actualizar(sql));
                }
                sonIguales(5, new RepositorioSolicitudesEnBd(bd).listar().size(), "los datos siguen completos");
            }
        });

        v.prueba("CP-67", "Un dato dañado en la base es un error interno (500), no un error del usuario (400)", () -> {
            Path dir = Files.createTempDirectory("sigsop-danado");
            Configuracion config = Configuracion.de(Map.of("servidor.puerto", "0", "servidor.host", "127.0.0.1",
                    "datos.directorio", dir.toString()));
            try (BaseDeDatos bd = PreparadorDeDatos.preparar(config)) {
                bd.actualizar("ALTER TABLE solicitudes DROP CONSTRAINT ck_solicitudes_estado");
                bd.actualizar("UPDATE solicitudes SET estado = 'DANADO' WHERE folio = 'SOL-2026-0001'");
            }
            Logger.getLogger("sigsop").setLevel(Level.OFF);
            ServidorWeb servidor = Aplicacion.iniciar(config, Clock.systemDefaultZone());
            try {
                Navegador n = new Navegador(servidor.puerto());
                sonIguales(303, n.iniciarSesion("coordinacion", "Coord2026").statusCode(), "inicio de sesión");
                HttpResponse<String> r = n.get("/solicitudes");
                sonIguales(500, r.statusCode(), "error interno");
                esVerdadero(!r.body().contains("DANADO") && !r.body().contains("SELECT"), "no revela detalles internos");
            } finally {
                servidor.detener();
                Logger.getLogger("sigsop").setLevel(Level.WARNING);
            }
        });

        v.prueba("CP-68", "Los cambios simultáneos al mismo usuario no se pierden", () -> {
            try (BaseDeDatos bd = PreparadorDeDatos.preparar(configuracion(Files.createTempDirectory("sigsop-simultaneos"), true))) {
                RepositorioUsuariosEnBd repo = new RepositorioUsuariosEnBd(bd);
                ExecutorService hilos = Executors.newFixedThreadPool(8);
                List<Future<?>> tareas = new ArrayList<>();
                for (int i = 0; i < 40; i++) {
                    tareas.add(hilos.submit(() -> repo.modificar(1, u -> u.setIntentosFallidos(u.getIntentosFallidos() + 1))));
                }
                for (Future<?> t : tareas) {
                    t.get();
                }
                hilos.shutdown();
                sonIguales(40, repo.buscarPorId(1).orElseThrow().getIntentosFallidos(), "40 incrementos en 8 hilos");
            }
        });

        v.prueba("CP-69", "Una base limpia inicia solo con la cuenta admin y no acepta inicializarse dos veces", () -> {
            Configuracion config = configuracion(Files.createTempDirectory("sigsop-limpia"), true);
            PreparadorDeDatos.inicializar(config, "admin@l.local", "Segura2026");
            try (Contenedor c = new Contenedor(config, Clock.systemDefaultZone())) {
                sonIguales(1, c.repositorios().usuarios().listar().size(), "solo admin, sin datos de demostración");
                sonIguales("admin@l.local", c.autenticacion().autenticar("admin", "Segura2026").getCorreo(), "puede entrar");
            }
            lanza(ErrorDePersistencia.class, () -> PreparadorDeDatos.inicializar(config, "otro@l.local", "Segura2026"));
            Configuracion conTsv = configuracion(copiaDeDatos101(), true);
            lanza(ErrorDePersistencia.class, () -> PreparadorDeDatos.inicializar(conTsv, "otro@l.local", "Segura2026"));
            sonIguales(7, MigradorTsv.hayDatos(conTsv.directorioDeDatos()) ? contarUsuarios(conTsv) : 0, "los TSV se migran igual");
        });
    }

    private static int contarUsuarios(Configuracion config) {
        try (BaseDeDatos bd = PreparadorDeDatos.preparar(config)) {
            return new RepositorioUsuariosEnBd(bd).listar().size();
        }
    }

    private static Path copiaDeDatos101() throws IOException {
        Path dir = Files.createTempDirectory("sigsop-101");
        for (Path original : archivosDe(DATOS_1_0_1)) {
            Files.copy(original, dir.resolve(original.getFileName()));
        }
        return dir;
    }

    private static List<Path> archivosDe(Path dir) throws IOException {
        try (var archivos = Files.list(dir)) {
            return archivos.sorted().toList();
        }
    }

    static Configuracion configuracion(Path dir, boolean semilla) {
        return Configuracion.de(Map.of("datos.directorio", dir.toString(), "persistencia.tipo", "bd",
                "datos.semilla", String.valueOf(semilla), "seguridad.iteracionesPbkdf2", "1000"));
    }
}
