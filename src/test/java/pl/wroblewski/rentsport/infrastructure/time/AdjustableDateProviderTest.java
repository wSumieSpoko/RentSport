package pl.wroblewski.rentsport.infrastructure.time;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import org.junit.jupiter.api.Test;

class AdjustableDateProviderTest {

    private final AdjustableDateProvider dates =
            new AdjustableDateProvider(Clock.fixed(Instant.parse("2026-11-02T10:00:00Z"), ZoneOffset.UTC));

    @Test
    void movesDateForward() {
        dates.moveForward(5);

        assertEquals(LocalDate.of(2026, 11, 7), dates.today());
    }

    @Test
    void cannotMoveDateBackwards() {
        assertThrows(IllegalArgumentException.class, () -> dates.moveForward(-1));
    }
}
