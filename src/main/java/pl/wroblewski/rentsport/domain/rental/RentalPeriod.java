package pl.wroblewski.rentsport.domain.rental;

import static java.time.temporal.ChronoUnit.DAYS;

import java.time.LocalDate;
import pl.wroblewski.rentsport.domain.common.InvalidValueException;

/**
 * Okres wypożyczenia: od dnia wydania sprzętu do planowanego dnia zwrotu.
 */
public record RentalPeriod(LocalDate start, LocalDate plannedEnd) {

    public RentalPeriod {
        if (start == null || plannedEnd == null) {
            throw new InvalidValueException("Daty okresu wypożyczenia są wymagane");
        }
        if (!plannedEnd.isAfter(start)) {
            throw new InvalidValueException("Planowany zwrot musi nastąpić po dniu wydania sprzętu");
        }
    }

    public static RentalPeriod startingOn(LocalDate start, int days) {
        if (days < 1) {
            throw new InvalidValueException("Wypożyczenie musi trwać co najmniej 1 dzień, podano: " + days);
        }
        return new RentalPeriod(start, start.plusDays(days));
    }

    public RentalPeriod extendedBy(int days) {
        return new RentalPeriod(start, plannedEnd.plusDays(days));
    }

    public long days() {
        return DAYS.between(start, plannedEnd);
    }

    public boolean isOverdueOn(LocalDate date) {
        return date.isAfter(plannedEnd);
    }

    public long overdueDays(LocalDate returnDate) {
        return Math.max(0, DAYS.between(plannedEnd, returnDate));
    }
}
