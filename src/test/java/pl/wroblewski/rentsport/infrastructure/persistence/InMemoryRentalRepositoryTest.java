package pl.wroblewski.rentsport.infrastructure.persistence;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;
import pl.wroblewski.rentsport.domain.common.Money;
import pl.wroblewski.rentsport.domain.customer.CustomerId;
import pl.wroblewski.rentsport.domain.equipment.Equipment;
import pl.wroblewski.rentsport.domain.equipment.EquipmentCategory;
import pl.wroblewski.rentsport.domain.equipment.EquipmentId;
import pl.wroblewski.rentsport.domain.rental.Rental;
import pl.wroblewski.rentsport.domain.rental.RentalId;
import pl.wroblewski.rentsport.domain.rental.RentalPeriod;

class InMemoryRentalRepositoryTest {

    private static final LocalDate START = LocalDate.of(2026, 11, 2);
    private final InMemoryRentalRepository repository = new InMemoryRentalRepository();

    private Rental rental(String customer, String equipmentId) {
        Equipment e = new Equipment(new EquipmentId(equipmentId), "Rower", EquipmentCategory.BIKE, Money.of(45));
        return Rental.open(repository.nextId(), new CustomerId(customer), List.of(e), RentalPeriod.startingOn(START, 2));
    }

    @Test
    void generatesConsecutiveIdentifiers() {
        assertEquals(new RentalId("W-1"), repository.nextId());
        assertEquals(new RentalId("W-2"), repository.nextId());
    }

    @Test
    void findsOnlyActiveRentalsOfGivenCustomer() {
        Rental active = rental("K-1", "ROW-1");
        Rental returned = rental("K-1", "ROW-2");
        returned.markReturned(START.plusDays(1));
        repository.save(active);
        repository.save(returned);
        repository.save(rental("K-2", "ROW-3"));

        assertEquals(List.of(active), repository.findActiveByCustomer(new CustomerId("K-1")));
    }

    @Test
    void returnsEmptyOptionalForUnknownId() {
        assertTrue(repository.findById(new RentalId("W-99")).isEmpty());
    }
}
