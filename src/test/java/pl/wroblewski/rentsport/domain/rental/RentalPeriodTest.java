package pl.wroblewski.rentsport.domain.rental;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import pl.wroblewski.rentsport.domain.common.InvalidValueException;

class RentalPeriodTest {

    private static final LocalDate MONDAY = LocalDate.of(2026, 11, 2);

    @Test
    void periodStartingOnDateLastsGivenNumberOfDays() {
        RentalPeriod period = RentalPeriod.startingOn(MONDAY, 3);

        assertEquals(LocalDate.of(2026, 11, 5), period.plannedEnd());
        assertEquals(3, period.days());
    }

    @Test
    void periodMustLastAtLeastOneDay() {
        assertThrows(InvalidValueException.class, () -> RentalPeriod.startingOn(MONDAY, 0));
        assertThrows(InvalidValueException.class, () -> new RentalPeriod(MONDAY, MONDAY));
    }

    @Test
    void returnOnPlannedEndIsNotOverdue() {
        RentalPeriod period = RentalPeriod.startingOn(MONDAY, 3);

        assertFalse(period.isOverdueOn(MONDAY.plusDays(3)));
        assertEquals(0, period.overdueDays(MONDAY.plusDays(1)));
    }

    @Test
    void returnAfterPlannedEndCountsOverdueDays() {
        RentalPeriod period = RentalPeriod.startingOn(MONDAY, 3);

        assertTrue(period.isOverdueOn(MONDAY.plusDays(5)));
        assertEquals(2, period.overdueDays(MONDAY.plusDays(5)));
    }
}
