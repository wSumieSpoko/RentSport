package pl.wroblewski.rentsport.domain.event;

import java.time.LocalDate;
import java.util.List;
import pl.wroblewski.rentsport.domain.customer.CustomerId;
import pl.wroblewski.rentsport.domain.equipment.EquipmentId;
import pl.wroblewski.rentsport.domain.rental.RentalId;

public record EquipmentRented(RentalId rentalId, CustomerId customerId, List<EquipmentId> equipmentIds,
                              LocalDate occurredOn) implements DomainEvent {

    public EquipmentRented {
        equipmentIds = List.copyOf(equipmentIds);
    }

    @Override
    public String description() {
        return "Wypożyczenie " + rentalId + ": klient " + customerId + " odebrał " + equipmentIds;
    }
}
