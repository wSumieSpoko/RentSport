package pl.wroblewski.rentsport.infrastructure.event;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import pl.wroblewski.rentsport.domain.event.RentalExtended;
import pl.wroblewski.rentsport.domain.rental.RentalId;

class ActivityLogTest {

    private static RentalExtended extended(String id) {
        return new RentalExtended(new RentalId(id), LocalDate.of(2026, 11, 9), LocalDate.of(2026, 11, 3));
    }

    @Test
    void keepsOnlyNewestEntriesUpToCapacity() {
        ActivityLog log = new ActivityLog(2);

        log.on(extended("W-1"));
        log.on(extended("W-2"));
        log.on(extended("W-3"));

        assertEquals(2, log.entries().size());
        assertEquals("[2026-11-03] Przedłużono W-3 do 2026-11-09", log.entries().get(1));
    }
}
