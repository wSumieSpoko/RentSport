package pl.wroblewski.rentsport.domain.rental;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;
import pl.wroblewski.rentsport.domain.common.BusinessRuleViolationException;
import pl.wroblewski.rentsport.domain.common.InvalidStateTransitionException;
import pl.wroblewski.rentsport.domain.common.Money;
import pl.wroblewski.rentsport.domain.customer.CustomerId;
import pl.wroblewski.rentsport.domain.equipment.Equipment;
import pl.wroblewski.rentsport.domain.equipment.EquipmentCategory;
import pl.wroblewski.rentsport.domain.equipment.EquipmentId;

class RentalTest {

    private static final LocalDate START = LocalDate.of(2026, 11, 2);
    private static final CustomerId CUSTOMER = new CustomerId("K-1");

    private static Equipment equipment(String id, long rate) {
        return new Equipment(new EquipmentId(id), "Sprzęt " + id, EquipmentCategory.SKIS, Money.of(rate));
    }

    private static Rental rentalOf(int days, Equipment... equipment) {
        return Rental.open(new RentalId("W-1"), CUSTOMER, List.of(equipment), RentalPeriod.startingOn(START, days));
    }

    @Test
    void openedRentalIsActiveAndSumsDailyRates() {
        Rental rental = rentalOf(3, equipment("NAR-1", 60), equipment("NAR-2", 45));

        assertTrue(rental.isActive());
        assertEquals(Money.of(105), rental.dailyTotal());
        assertEquals(2, rental.items().size());
    }

    @Test
    void rentalCannotContainMoreThanThreeItems() {
        assertThrows(BusinessRuleViolationException.class, () -> rentalOf(3,
                equipment("A-1", 10), equipment("A-2", 10), equipment("A-3", 10), equipment("A-4", 10)));
    }

    @Test
    void rentalCannotContainSameEquipmentTwice() {
        Equipment skis = equipment("NAR-1", 60);

        assertThrows(BusinessRuleViolationException.class, () -> rentalOf(3, skis, skis));
    }

    @Test
    void newRentalCanLastFourteenDays() {
        assertEquals(14, rentalOf(14, equipment("NAR-1", 60)).period().days());
    }

    @Test
    void newRentalCannotBeLongerThanFourteenDays() {
        assertThrows(BusinessRuleViolationException.class, () -> rentalOf(15, equipment("NAR-1", 60)));
    }

    @Test
    void returnedRentalIsNoLongerActive() {
        Rental rental = rentalOf(3, equipment("NAR-1", 60));

        rental.markReturned(START.plusDays(2));

        assertFalse(rental.isActive());
        assertEquals(START.plusDays(2), rental.returnDate().orElseThrow());
    }

    @Test
    void rentalCannotBeReturnedTwice() {
        Rental rental = rentalOf(3, equipment("NAR-1", 60));
        rental.markReturned(START.plusDays(3));

        assertThrows(InvalidStateTransitionException.class, () -> rental.markReturned(START.plusDays(4)));
    }

    @Test
    void returnDateCannotPrecedeStart() {
        Rental rental = rentalOf(3, equipment("NAR-1", 60));

        assertThrows(BusinessRuleViolationException.class, () -> rental.markReturned(START.minusDays(1)));
    }

    @Test
    void itemsListCannotBeModifiedFromOutside() {
        Rental rental = rentalOf(3, equipment("NAR-1", 60));

        assertThrows(UnsupportedOperationException.class, () -> rental.items().clear());
    }
}
