package pl.wroblewski.rentsport.infrastructure.time;

import java.time.Clock;
import java.time.LocalDate;
import pl.wroblewski.rentsport.application.DateProvider;

/**
 * Data systemowa z możliwością przesunięcia do przodu - służy do demonstracji
 * reguł zależnych od czasu (zwłoka, przedłużenie) w interfejsie konsolowym.
 */
public class AdjustableDateProvider implements DateProvider {

    private final Clock clock;
    private long offsetDays;

    public AdjustableDateProvider(Clock clock) {
        this.clock = clock;
    }

    @Override
    public LocalDate today() {
        return LocalDate.now(clock).plusDays(offsetDays);
    }

    public void moveForward(int days) {
        if (days < 1) {
            throw new IllegalArgumentException("Datę można przesunąć tylko do przodu");
        }
        offsetDays += days;
    }
}
