package sigsop.pruebas;

import static sigsop.pruebas.Verificador.esVerdadero;
import static sigsop.pruebas.Verificador.lanza;
import static sigsop.pruebas.Verificador.sonIguales;

import sigsop.dominio.AccesoDenegado;
import sigsop.dominio.ErrorDeValidacion;
import sigsop.dominio.OperacionNoPermitida;
import sigsop.dominio.Rol;
import sigsop.dominio.Solicitud;
import sigsop.dominio.Usuario;
import sigsop.servicios.DatosNuevaSolicitud;

/** Pruebas de administración de usuarios y catálogos (RF-09). */
final class PruebasDeAdministracion {

    private PruebasDeAdministracion() {
    }

    static void ejecutar(Verificador v) {
        v.grupo("Administración de usuarios y catálogos (CU-08)", "Funcional");

        v.prueba("CP-20", "El administrador da de alta y modifica usuarios con validación de datos (RF-09)", () -> {
            Escenario e = new Escenario();
            Usuario nuevo = e.usuarios.crear(e.admin, " Tecnico3 ", "Luis Nuevo", "luis@laboratorios.local", "TECNICO", "Clave2026");
            sonIguales("tecnico3", nuevo.getNombreUsuario(), "nombre de usuario normalizado");
            esVerdadero(!nuevo.getHashContrasena().contains("Clave2026"), "la contraseña no se guarda en claro");
            ErrorDeValidacion error = lanza(ErrorDeValidacion.class, () ->
                    e.usuarios.crear(e.admin, "tecnico3", "x", "correo-invalido", "JEFE", "corta"));
            sonIguales(5, error.getErrores().size(), "usuario duplicado, nombre, correo, rol y contraseña");
            e.usuarios.modificar(e.admin, nuevo.getId(), "Luis Nuevo Pérez", "luis.p@laboratorios.local", "COORDINADOR");
            sonIguales(Rol.COORDINADOR, e.repoUsuarios.buscarPorId(nuevo.getId()).orElseThrow().getRol(), "rol modificado");
            lanza(AccesoDenegado.class, () -> e.usuarios.crear(e.coordinador, "otro", "Otro Usuario", "o@l.local", "TECNICO", "Clave2026"));
            lanza(OperacionNoPermitida.class, () -> e.usuarios.modificar(e.admin, e.admin.getId(), "Admin", "a@l.local", "TECNICO"));
            esVerdadero(e.usuarios.tecnicosActivos().stream().noneMatch(u -> u.getId() == nuevo.getId()),
                    "el usuario promovido a coordinador ya no figura como técnico");
            sonIguales(2, e.usuarios.tecnicosActivos().size(), "técnicos activos del escenario");
        });

        v.prueba("CP-21", "Un usuario dado de baja no inicia sesión y su historial se conserva (RF-09, EA-08)", () -> {
            Escenario e = new Escenario();
            Solicitud s = e.registrar(e.datosValidos());
            e.usuarios.cambiarActivo(e.admin, e.docente.getId(), false);
            OperacionNoPermitida error = lanza(OperacionNoPermitida.class, () ->
                    e.autenticacion.autenticar("docente", Escenario.CONTRASENA));
            esVerdadero(error.getMessage().contains("baja"), "mensaje de cuenta dada de baja");
            sonIguales(1, e.repoSolicitudes.historial(s.getFolio()).size(), "historial conservado");
            sonIguales(s.getFolio(), e.solicitudes.consultar(e.coordinador, s.getFolio()).getFolio(), "la solicitud sigue consultable");
            lanza(OperacionNoPermitida.class, () -> e.usuarios.cambiarActivo(e.admin, e.admin.getId(), false));
            e.usuarios.cambiarActivo(e.admin, e.docente.getId(), true);
            sonIguales(e.docente.getId(), e.autenticacion.autenticar("docente", Escenario.CONTRASENA).getId(), "reactivado");
        });

        v.prueba("CP-22", "Catálogos: alta, modificación y baja lógica; lo inactivo no se ofrece ni se acepta al registrar (RF-09)", () -> {
            Escenario e = new Escenario();
            var lab = e.catalogos.agregarLaboratorio(e.admin, "Laboratorio 3", "Edificio B");
            var equipo = e.catalogos.agregarEquipo(e.admin, String.valueOf(lab.getId()), "L3-PC01", "Escritorio");
            var tipo = e.catalogos.agregarTipo(e.admin, "Teclado dañado");
            lanza(ErrorDeValidacion.class, () -> e.catalogos.agregarLaboratorio(e.admin, "laboratorio 3", "Duplicado"));
            lanza(ErrorDeValidacion.class, () -> e.catalogos.agregarEquipo(e.admin, "999", "X-1", "Sin laboratorio"));
            lanza(AccesoDenegado.class, () -> e.catalogos.agregarTipo(e.tecnico1, "Otro tipo"));
            e.catalogos.modificar(e.admin, "equipo", equipo.getId(), "L3-PC01A", "Escritorio renovado");
            sonIguales("L3-PC01A", e.catalogos.nombreEquipo(equipo.getId()), "código modificado");
            e.catalogos.cambiarActivo(e.admin, "tipo", tipo.getId(), false);
            esVerdadero(e.catalogos.tiposActivos().stream().noneMatch(t -> t.getId() == tipo.getId()), "el tipo inactivo no se ofrece");
            ErrorDeValidacion error = lanza(ErrorDeValidacion.class, () -> e.solicitudes.registrar(e.docente,
                    new DatosNuevaSolicitud(String.valueOf(lab.getId()), String.valueOf(equipo.getId()), String.valueOf(tipo.getId()),
                            "Descripción suficiente.", "no"), true));
            esVerdadero(error.getErrores().containsKey("tipoFalla"), "no acepta un tipo inactivo");
        });
    }
}
