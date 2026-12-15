package sigsop.pruebas;

import static sigsop.pruebas.Verificador.esVerdadero;
import static sigsop.pruebas.Verificador.lanza;
import static sigsop.pruebas.Verificador.sonIguales;

import sigsop.dominio.ErrorDeValidacion;
import sigsop.dominio.OperacionNoPermitida;
import sigsop.dominio.Usuario;
import sigsop.servicios.CifradorDeContrasenas;
import sigsop.servicios.ServicioAutenticacion;

/** Pruebas de autenticación y protección de contraseñas (RF-10, RNF-03). */
final class PruebasDeSeguridad {

    private PruebasDeSeguridad() {
    }

    static void ejecutar(Verificador v) {
        v.grupo("Autenticación y contraseñas", "Seguridad");

        v.prueba("CP-23", "Inicio de sesión: credenciales válidas entran; inválidas reciben un mensaje genérico (RF-10)", () -> {
            Escenario e = new Escenario();
            Usuario u = e.autenticacion.autenticar("  DOCENTE ", Escenario.CONTRASENA);
            sonIguales(e.docente.getId(), u.getId(), "usuario autenticado (sin distinguir mayúsculas)");
            OperacionNoPermitida malaClave = lanza(OperacionNoPermitida.class, () -> e.autenticacion.autenticar("docente", "otra"));
            OperacionNoPermitida inexistente = lanza(OperacionNoPermitida.class, () -> e.autenticacion.autenticar("nadie", "otra"));
            sonIguales(ServicioAutenticacion.CREDENCIALES_INVALIDAS, malaClave.getMessage(), "mensaje genérico");
            sonIguales(malaClave.getMessage(), inexistente.getMessage(), "no revela si el usuario existe");
            lanza(OperacionNoPermitida.class, () -> e.autenticacion.autenticar(null, null));
        });

        v.prueba("CP-24", "Tras 5 intentos fallidos la cuenta se bloquea 15 minutos, incluso con la contraseña correcta (RNF-03)", () -> {
            Escenario e = new Escenario();
            for (int i = 0; i < 4; i++) {
                lanza(OperacionNoPermitida.class, () -> e.autenticacion.autenticar("alumno", "incorrecta"));
            }
            sonIguales(e.alumno.getId(), e.autenticacion.autenticar("alumno", Escenario.CONTRASENA).getId(),
                    "4 fallos no bloquean y el éxito reinicia el contador");
            for (int i = 0; i < 5; i++) {
                lanza(OperacionNoPermitida.class, () -> e.autenticacion.autenticar("alumno", "incorrecta"));
            }
            OperacionNoPermitida bloqueo = lanza(OperacionNoPermitida.class, () ->
                    e.autenticacion.autenticar("alumno", Escenario.CONTRASENA));
            esVerdadero(bloqueo.getMessage().contains("bloqueada"), "mensaje de bloqueo");
            e.reloj.avanzarMinutos(14);
            lanza(OperacionNoPermitida.class, () -> e.autenticacion.autenticar("alumno", Escenario.CONTRASENA));
            e.reloj.avanzarMinutos(1);
            sonIguales(e.alumno.getId(), e.autenticacion.autenticar("alumno", Escenario.CONTRASENA).getId(),
                    "a los 15 minutos se desbloquea");
        });

        v.prueba("CP-25", "Las contraseñas se guardan con PBKDF2 y sal única; se verifican y se exige la política mínima (RNF-03)", () -> {
            CifradorDeContrasenas c = new CifradorDeContrasenas(1_000);
            String h1 = c.cifrar("Secreta2026");
            String h2 = c.cifrar("Secreta2026");
            esVerdadero(!h1.equals(h2), "misma contraseña, hashes distintos (sal)");
            esVerdadero(h1.startsWith("pbkdf2-sha256$1000$") && !h1.contains("Secreta2026"), "formato y sin texto claro");
            esVerdadero(c.verificar("Secreta2026", h1) && !c.verificar("secreta2026", h1), "verificación exacta");
            esVerdadero(!c.verificar("Secreta2026", "texto-plano") && !c.verificar("Secreta2026", null), "hash corrupto no valida");
            lanza(IllegalArgumentException.class, () -> new CifradorDeContrasenas(10));
            for (String debil : new String[] {"corta1", "solamenteletras", "1234567890", "a1".repeat(33)}) {
                lanza(ErrorDeValidacion.class, () -> ServicioAutenticacion.validarPolitica(debil));
            }
            Escenario e = new Escenario();
            lanza(ErrorDeValidacion.class, () -> e.autenticacion.cambiarContrasena(e.docente, "mala", "Nueva2026", "Nueva2026"));
            lanza(ErrorDeValidacion.class, () -> e.autenticacion.cambiarContrasena(e.docente, Escenario.CONTRASENA, "Nueva2026", "Otra2026"));
            e.autenticacion.cambiarContrasena(e.docente, Escenario.CONTRASENA, "Nueva2026", "Nueva2026");
            sonIguales(e.docente.getId(), e.autenticacion.autenticar("docente", "Nueva2026").getId(), "entra con la nueva");
        });
    }
}
