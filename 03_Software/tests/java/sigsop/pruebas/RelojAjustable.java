package sigsop.pruebas;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZoneOffset;

/** Reloj de pruebas que se puede fijar y adelantar, para verificar reglas de tiempo de forma determinista. */
final class RelojAjustable extends Clock {

    private Instant ahora;

    RelojAjustable(LocalDateTime inicio) {
        this.ahora = inicio.toInstant(ZoneOffset.UTC);
    }

    void fijar(LocalDateTime momento) {
        this.ahora = momento.toInstant(ZoneOffset.UTC);
    }

    void avanzarMinutos(long minutos) {
        this.ahora = ahora.plus(Duration.ofMinutes(minutos));
    }

    @Override
    public ZoneId getZone() {
        return ZoneOffset.UTC;
    }

    @Override
    public Clock withZone(ZoneId zona) {
        return this;
    }

    @Override
    public Instant instant() {
        return ahora;
    }
}
