package pl.wroblewski.rentsport.domain.rental;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;
import pl.wroblewski.rentsport.domain.common.BusinessRuleViolationException;
import pl.wroblewski.rentsport.domain.common.InvalidStateTransitionException;
import pl.wroblewski.rentsport.domain.common.InvalidValueException;
import pl.wroblewski.rentsport.domain.common.Money;
import pl.wroblewski.rentsport.domain.customer.CustomerId;
import pl.wroblewski.rentsport.domain.equipment.Equipment;
import pl.wroblewski.rentsport.domain.equipment.EquipmentCategory;
import pl.wroblewski.rentsport.domain.equipment.EquipmentId;

/**
 * Reguła: aktywne, nieprzeterminowane wypożyczenie można przedłużyć jeden raz
 * o 1-10 dni, a łączny okres nie może przekroczyć 21 dni.
 */
class RentalExtensionTest {

    private static final LocalDate START = LocalDate.of(2026, 11, 2);

    private static Rental rentalFor(int days) {
        Equipment bike = new Equipment(new EquipmentId("ROW-1"), "Kross Hexagon", EquipmentCategory.BIKE, Money.of(40));
        return Rental.open(new RentalId("W-1"), new CustomerId("K-1"), List.of(bike), RentalPeriod.startingOn(START, days));
    }

    @Test
    void activeRentalCanBeExtendedBeforePlannedEnd() {
        Rental rental = rentalFor(5);

        rental.extend(3, START.plusDays(4));

        assertEquals(START.plusDays(8), rental.period().plannedEnd());
        assertEquals(8, rental.period().days());
    }

    @Test
    void rentalCanBeExtendedOnlyOnce() {
        Rental rental = rentalFor(5);
        rental.extend(2, START.plusDays(1));

        assertThrows(BusinessRuleViolationException.class, () -> rental.extend(2, START.plusDays(2)));
    }

    @Test
    void overdueRentalCannotBeExtended() {
        Rental rental = rentalFor(5);

        assertThrows(BusinessRuleViolationException.class, () -> rental.extend(2, START.plusDays(6)));
    }

    @Test
    void totalPeriodCannotExceedTwentyOneDays() {
        Rental rental = rentalFor(14);

        assertThrows(BusinessRuleViolationException.class, () -> rental.extend(8, START.plusDays(1)));
    }

    @Test
    void extensionMustLastFromOneToTenDays() {
        Rental rental = rentalFor(5);

        assertThrows(InvalidValueException.class, () -> rental.extend(0, START.plusDays(1)));
    }

    @Test
    void returnedRentalCannotBeExtended() {
        Rental rental = rentalFor(5);
        rental.markReturned(START.plusDays(2));

        assertThrows(InvalidStateTransitionException.class, () -> rental.extend(2, START.plusDays(2)));
    }
}
