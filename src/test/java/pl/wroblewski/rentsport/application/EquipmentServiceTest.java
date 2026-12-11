package pl.wroblewski.rentsport.application;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import pl.wroblewski.rentsport.domain.common.InvalidStateTransitionException;
import pl.wroblewski.rentsport.domain.common.Money;
import pl.wroblewski.rentsport.domain.equipment.Equipment;
import pl.wroblewski.rentsport.domain.equipment.EquipmentCategory;
import pl.wroblewski.rentsport.domain.equipment.EquipmentFactory;
import pl.wroblewski.rentsport.domain.equipment.EquipmentId;
import pl.wroblewski.rentsport.infrastructure.persistence.InMemoryEquipmentRepository;

class EquipmentServiceTest {

    private final EquipmentService service = new EquipmentService(new InMemoryEquipmentRepository(), new EquipmentFactory());

    @Test
    void addedEquipmentIsAvailableForRent() {
        Equipment bike = service.addEquipment(EquipmentCategory.BIKE, "Kross Level", Optional.empty());

        assertEquals(List.of(bike), service.availableEquipment());
        assertEquals(Money.of(45), bike.dailyRate());
    }

    @Test
    void equipmentInServiceIsNotListedAsAvailable() {
        Equipment bike = service.addEquipment(EquipmentCategory.BIKE, "Kross Level", Optional.of(Money.of(50)));

        service.sendToService(bike.id());

        assertEquals(List.of(), service.availableEquipment());
        assertEquals(1, service.allEquipment().size());
    }

    @Test
    void equipmentCannotReturnFromServiceIfItWasNotThere() {
        Equipment bike = service.addEquipment(EquipmentCategory.BIKE, "Kross Level", Optional.empty());

        assertThrows(InvalidStateTransitionException.class, () -> service.returnFromService(bike.id()));
    }

    @Test
    void unknownEquipmentIsReported() {
        assertThrows(NotFoundException.class, () -> service.sendToService(new EquipmentId("ROW-99")));
    }
}
