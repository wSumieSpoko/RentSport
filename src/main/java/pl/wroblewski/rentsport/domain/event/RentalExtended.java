package pl.wroblewski.rentsport.domain.event;

import java.time.LocalDate;
import pl.wroblewski.rentsport.domain.rental.RentalId;

public record RentalExtended(RentalId rentalId, LocalDate newPlannedEnd, LocalDate occurredOn)
        implements DomainEvent {

    @Override
    public String description() {
        return "Przedłużono " + rentalId + " do " + newPlannedEnd;
    }
}
