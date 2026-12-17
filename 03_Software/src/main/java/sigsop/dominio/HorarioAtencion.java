package sigsop.dominio;

import java.time.DayOfWeek;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.EnumSet;
import java.util.Objects;
import java.util.Set;

/**
 * Horario de atención del servicio de soporte (RNF-04: lunes a sábado de 7:00 a 21:00).
 * Calcula los minutos hábiles transcurridos entre dos instantes, que se usan para
 * marcar como «vencidas» las solicitudes de prioridad Alta (RN-03).
 */
public final class HorarioAtencion {

    private final Set<DayOfWeek> dias;
    private final LocalTime inicio;
    private final LocalTime fin;

    /**
     * Crea un horario.
     *
     * @param dias   días hábiles
     * @param inicio hora de inicio de la jornada
     * @param fin    hora de fin de la jornada (posterior al inicio)
     */
    public HorarioAtencion(Set<DayOfWeek> dias, LocalTime inicio, LocalTime fin) {
        if (!fin.isAfter(inicio)) {
            throw new IllegalArgumentException("La hora de fin debe ser posterior a la de inicio");
        }
        this.dias = EnumSet.copyOf(Objects.requireNonNull(dias));
        this.inicio = inicio;
        this.fin = fin;
    }

    /**
     * Horario definido en el SRS: lunes a sábado de 7:00 a 21:00.
     *
     * @return horario estándar
     */
    public static HorarioAtencion estandar() {
        return new HorarioAtencion(EnumSet.range(DayOfWeek.MONDAY, DayOfWeek.SATURDAY),
                LocalTime.of(7, 0), LocalTime.of(21, 0));
    }

    /**
     * Minutos dentro del horario de atención entre dos instantes. Los minutos fuera
     * del horario (noches, domingos) no cuentan. Los segundos se acumulan entre días y
     * solo se descartan al final, para no perder hasta un minuto por cada día cruzado.
     *
     * @param desde instante inicial
     * @param hasta instante final
     * @return minutos hábiles (0 si {@code hasta} no es posterior a {@code desde})
     */
    public long minutosHabilesEntre(LocalDateTime desde, LocalDateTime hasta) {
        if (!hasta.isAfter(desde)) {
            return 0;
        }
        Duration acumulado = Duration.ZERO;
        for (LocalDate dia = desde.toLocalDate(); !dia.isAfter(hasta.toLocalDate()); dia = dia.plusDays(1)) {
            if (!dias.contains(dia.getDayOfWeek())) {
                continue;
            }
            LocalDateTime aperturaDelDia = dia.atTime(inicio);
            LocalDateTime cierreDelDia = dia.atTime(fin);
            LocalDateTime a = desde.isAfter(aperturaDelDia) ? desde : aperturaDelDia;
            LocalDateTime b = hasta.isBefore(cierreDelDia) ? hasta : cierreDelDia;
            if (b.isAfter(a)) {
                acumulado = acumulado.plus(Duration.between(a, b));
            }
        }
        return acumulado.toMinutes();
    }

    /** @return días hábiles */
    public Set<DayOfWeek> getDias() { return EnumSet.copyOf(dias); }
    /** @return hora de inicio */
    public LocalTime getInicio() { return inicio; }
    /** @return hora de fin */
    public LocalTime getFin() { return fin; }
}
