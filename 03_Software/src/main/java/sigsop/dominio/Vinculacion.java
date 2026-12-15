package sigsop.dominio;

import java.time.LocalDateTime;

/**
 * Registro de que un usuario reportó la misma falla que una solicitud abierta y
 * decidió vincularse en lugar de crear otra (RF-02).
 *
 * @param folio     solicitud existente
 * @param usuarioId usuario que se vinculó
 * @param fecha     fecha y hora de la vinculación
 */
public record Vinculacion(String folio, long usuarioId, LocalDateTime fecha) {
}
