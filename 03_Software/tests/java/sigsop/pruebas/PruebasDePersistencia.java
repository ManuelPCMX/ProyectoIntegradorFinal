package sigsop.pruebas;

import static sigsop.pruebas.Verificador.esVerdadero;
import static sigsop.pruebas.Verificador.sonIguales;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import sigsop.config.CargadorDeSemilla;
import sigsop.config.Configuracion;
import sigsop.config.Contenedor;
import sigsop.dominio.EstadoSolicitud;
import sigsop.dominio.Laboratorio;
import sigsop.dominio.Prioridad;
import sigsop.dominio.Rol;
import sigsop.dominio.Solicitud;
import sigsop.dominio.TipoFalla;
import sigsop.dominio.Usuario;
import sigsop.persistencia.ArchivoTabular;
import sigsop.persistencia.FabricaDeRepositorios;
import sigsop.servicios.DatosNuevaSolicitud;

/** Pruebas de persistencia en archivos y carga de datos semilla. */
final class PruebasDePersistencia {

    private PruebasDePersistencia() {
    }

    static void ejecutar(Verificador v) {
        v.grupo("Persistencia en archivos", "Integración");

        v.prueba("CP-26", "Los datos se recuperan tras reiniciar; tabuladores, saltos de línea y tildes se conservan", () -> {
            Path dir = Files.createTempDirectory("sigsop-datos");
            Configuracion config = configuracion(dir, false);
            RelojAjustable reloj = new RelojAjustable(LocalDateTime.of(2026, 12, 7, 9, 0));
            Contenedor c1 = new Contenedor(config, reloj);
            Usuario admin = c1.repositorios().usuarios().guardar(new Usuario(0, "admin", "Admin", "a@l.local",
                    Rol.ADMINISTRADOR, "pbkdf2-sha256$1000$x$y", true));
            Laboratorio lab = c1.catalogos().agregarLaboratorio(admin, "Laboratorio Ñandú", "Edificio «A»");
            TipoFalla tipo = c1.catalogos().agregarTipo(admin, "No enciende");
            Usuario coord = c1.repositorios().usuarios().guardar(new Usuario(0, "coord", "Coord", "c@l.local",
                    Rol.COORDINADOR, "h", true));
            Usuario tec = c1.repositorios().usuarios().guardar(new Usuario(0, "tec", "Tec", "t@l.local", Rol.TECNICO, "h", true));
            String descripcion = "Línea 1\tcon tabulador\nLínea 2 con \\ barra";
            Solicitud s = c1.solicitudes().registrar(admin, new DatosNuevaSolicitud(String.valueOf(lab.getId()),
                    DatosNuevaSolicitud.SIN_EQUIPO, String.valueOf(tipo.getId()), descripcion, "no"), false).creada();
            c1.solicitudes().asignar(coord, s.getFolio(), tec.getId(), Prioridad.BAJA);

            Contenedor c2 = new Contenedor(config, reloj);
            Solicitud recuperada = c2.repositorios().solicitudes().buscar(s.getFolio()).orElseThrow();
            sonIguales(descripcion, recuperada.getDescripcion(), "descripción con caracteres especiales");
            sonIguales(EstadoSolicitud.ASIGNADA, recuperada.getEstado(), "estado");
            sonIguales(Prioridad.BAJA, recuperada.getPrioridad(), "prioridad");
            sonIguales(2, c2.repositorios().solicitudes().historial(s.getFolio()).size(), "historial");
            sonIguales("Laboratorio Ñandú", c2.catalogos().nombreLaboratorio(lab.getId()), "texto con ñ y tildes");
            sonIguales(2, c2.repositorios().notificaciones().deUsuario(admin.getId()).size(), "notificaciones persistidas");
            sonIguales("SOL-2026-0002", c2.repositorios().solicitudes().siguienteFolio(2026), "el folio continúa tras reiniciar");
            esVerdadero(Files.readString(dir.resolve("correos-salientes.txt")).contains("To: a@l.local"), "buzón de salida");
        });

        v.prueba("CP-27", "La reescritura de tablas es atómica: no deja temporales y la tabla queda legible", () -> {
            Path dir = Files.createTempDirectory("sigsop-tabla");
            ArchivoTabular t = new ArchivoTabular(dir.resolve("prueba.tsv"), "id", "texto");
            t.escribir(List.of(new String[] {"1", "uno"}, new String[] {"2", null}));
            t.agregar(new String[] {"3", "tres\tcon tab"});
            t.escribir(List.<String[]>of(new String[] {"1", "uno reescrito"}));
            sonIguales(List.of("prueba.tsv"), Files.list(dir).map(p -> p.getFileName().toString()).sorted().toList(),
                    "solo queda la tabla, sin .tmp");
            List<String[]> filas = t.leer();
            sonIguales(1, filas.size(), "una fila tras reescribir");
            sonIguales("uno reescrito", filas.get(0)[1], "contenido");
            sonIguales(0, new ArchivoTabular(dir.resolve("no-existe.tsv"), "id").leer().size(), "tabla ausente = vacía");
            Verificador.lanza(IllegalArgumentException.class, () -> t.escribir(List.<String[]>of(new String[] {"solo-una-columna"})));
        });

        v.prueba("CP-28", "La semilla ficticia se carga en un directorio vacío y nunca sobrescribe datos existentes", () -> {
            Path dir = Files.createTempDirectory("sigsop-semilla");
            boolean cargada = CargadorDeSemilla.cargarSiEstaVacio(dir);
            esVerdadero(cargada, "se cargó la semilla");
            Contenedor c = new Contenedor(configuracion(dir, true), Clock.systemDefaultZone());
            esVerdadero(c.repositorios().usuarios().buscarPorNombreUsuario("coordinacion").isPresent(), "usuario semilla");
            esVerdadero(c.repositorios().catalogos().laboratorios().size() >= 3, "laboratorios semilla");
            sonIguales(5, c.repositorios().solicitudes().listar().size(), "solicitudes de demostración");
            Files.writeString(dir.resolve("usuarios.tsv"), "id\tusuario\n");
            esVerdadero(!CargadorDeSemilla.cargarSiEstaVacio(dir), "no vuelve a cargar");
            sonIguales("id\tusuario\n", Files.readString(dir.resolve("usuarios.tsv")), "no sobrescribe");
            FabricaDeRepositorios memoria = FabricaDeRepositorios.crear("memoria", dir);
            sonIguales(0, memoria.usuarios().listar().size(), "la fábrica en memoria no lee archivos");
            Verificador.lanza(IllegalArgumentException.class, () -> FabricaDeRepositorios.crear("mysql", dir));
        });
    }

    static Configuracion configuracion(Path dir, boolean semilla) {
        return Configuracion.de(Map.of("datos.directorio", dir.toString(), "persistencia.tipo", "archivo",
                "datos.semilla", String.valueOf(semilla), "seguridad.iteracionesPbkdf2", "1000"));
    }
}
