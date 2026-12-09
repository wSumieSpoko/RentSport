package pl.wroblewski.rentsport.domain.event;

import java.time.LocalDate;

/**
 * Fakt, który zaszedł w domenie wypożyczalni.
 */
public sealed interface DomainEvent permits EquipmentRented, RentalReturned, RentalExtended {

    LocalDate occurredOn();

    String description();
}
