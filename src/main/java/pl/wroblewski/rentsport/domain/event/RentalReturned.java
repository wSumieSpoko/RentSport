package pl.wroblewski.rentsport.domain.event;

import java.time.LocalDate;
import pl.wroblewski.rentsport.domain.common.Money;
import pl.wroblewski.rentsport.domain.rental.RentalId;

public record RentalReturned(RentalId rentalId, Money total, long overdueDays, LocalDate occurredOn)
        implements DomainEvent {

    @Override
    public String description() {
        String delay = overdueDays > 0 ? " (zwłoka: " + overdueDays + " dni)" : "";
        return "Zwrot " + rentalId + ", należność " + total + delay;
    }
}
