package pl.wroblewski.rentsport.domain.equipment;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;
import pl.wroblewski.rentsport.domain.common.InvalidStateTransitionException;
import pl.wroblewski.rentsport.domain.common.InvalidValueException;
import pl.wroblewski.rentsport.domain.common.Money;

class EquipmentTest {

    private final Equipment skis = new Equipment(new EquipmentId("NAR-1"), "Atomic Redster", EquipmentCategory.SKIS, Money.of(60));

    @Test
    void newEquipmentIsAvailable() {
        assertEquals(EquipmentStatus.AVAILABLE, skis.status());
    }

    @Test
    void availableEquipmentCanBeRentedAndGivenBack() {
        skis.rentOut();
        assertEquals(EquipmentStatus.RENTED, skis.status());

        skis.giveBack();
        assertEquals(EquipmentStatus.AVAILABLE, skis.status());
    }

    @Test
    void rentedEquipmentCannotBeRentedAgain() {
        skis.rentOut();

        assertThrows(InvalidStateTransitionException.class, skis::rentOut);
    }

    @Test
    void equipmentInServiceCannotBeRented() {
        skis.sendToService();

        assertThrows(InvalidStateTransitionException.class, skis::rentOut);
    }

    @Test
    void rentedEquipmentCannotBeSentToService() {
        skis.rentOut();

        assertThrows(InvalidStateTransitionException.class, skis::sendToService);
    }

    @Test
    void equipmentReturnsFromServiceAsAvailable() {
        skis.sendToService();
        skis.returnFromService();

        assertEquals(EquipmentStatus.AVAILABLE, skis.status());
    }

    @Test
    void equipmentRequiresPositiveDailyRate() {
        assertThrows(InvalidValueException.class,
                () -> new Equipment(new EquipmentId("ROW-1"), "Kross", EquipmentCategory.BIKE, Money.ZERO));
    }
}
