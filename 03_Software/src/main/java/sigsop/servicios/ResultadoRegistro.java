package sigsop.servicios;

import java.util.List;
import sigsop.dominio.Solicitud;

/**
 * Resultado de intentar registrar una solicitud: o se creó, o se encontraron
 * posibles duplicados que el usuario debe revisar antes de continuar (RF-02).
 *
 * @param creada             solicitud creada, o {@code null}
 * @param posiblesDuplicados solicitudes abiertas con la misma falla (vacío si se creó)
 */
public record ResultadoRegistro(Solicitud creada, List<Solicitud> posiblesDuplicados) {

    /** @return {@code true} si la solicitud se creó */
    public boolean seCreo() {
        return creada != null;
    }
}
