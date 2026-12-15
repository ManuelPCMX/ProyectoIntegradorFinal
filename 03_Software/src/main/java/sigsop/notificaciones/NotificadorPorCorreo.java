package sigsop.notificaciones;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import sigsop.dominio.Usuario;
import sigsop.persistencia.RepositorioSolicitudes;
import sigsop.persistencia.RepositorioUsuarios;

/**
 * Oyente que prepara el correo de aviso al solicitante (RF-05). Por la solicitud de
 * cambio CC-02 (no hay servidor SMTP institucional confirmado, supuesto S-09), los
 * mensajes se depositan en un buzón de salida en archivo con formato RFC 5322
 * simplificado, listo para que un adaptador SMTP los envíe en una versión futura.
 */
public final class NotificadorPorCorreo implements OyenteDeSolicitudes {

    private final Path buzonDeSalida;
    private final RepositorioUsuarios usuarios;
    private final RepositorioSolicitudes solicitudes;

    /**
     * Crea el oyente.
     *
     * @param buzonDeSalida archivo donde se acumulan los correos
     * @param usuarios      repositorio de usuarios (correos de destino)
     * @param solicitudes   repositorio de solicitudes (vinculados)
     */
    public NotificadorPorCorreo(Path buzonDeSalida, RepositorioUsuarios usuarios, RepositorioSolicitudes solicitudes) {
        this.buzonDeSalida = buzonDeSalida;
        this.usuarios = usuarios;
        this.solicitudes = solicitudes;
    }

    @Override
    public synchronized void alOcurrir(EventoDeSolicitud evento) {
        StringBuilder correos = new StringBuilder();
        for (long id : Destinatarios.de(evento.solicitud(), solicitudes)) {
            usuarios.buscarPorId(id).map(Usuario::getCorreo).filter(c -> c != null && !c.isBlank()).ifPresent(correo ->
                correos.append("Date: ").append(evento.fecha()).append('\n')
                       .append("From: sigsop-lab@laboratorios.local\n")
                       .append("To: ").append(correo).append('\n')
                       .append("Subject: ").append(Destinatarios.asunto(evento)).append('\n')
                       .append('\n').append(Destinatarios.mensaje(evento)).append('\n')
                       .append("----\n"));
        }
        if (correos.length() == 0) {
            return;
        }
        try {
            if (buzonDeSalida.getParent() != null) {
                Files.createDirectories(buzonDeSalida.getParent());
            }
            Files.writeString(buzonDeSalida, correos, StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        } catch (IOException e) {
            throw new UncheckedIOException("No se pudo escribir en el buzón de salida", e);
        }
    }
}
