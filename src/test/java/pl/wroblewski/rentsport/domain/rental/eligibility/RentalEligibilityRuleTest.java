package pl.wroblewski.rentsport.domain.rental.eligibility;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;
import pl.wroblewski.rentsport.domain.common.BusinessRuleViolationException;
import pl.wroblewski.rentsport.domain.common.Money;
import pl.wroblewski.rentsport.domain.customer.Customer;
import pl.wroblewski.rentsport.domain.customer.CustomerId;
import pl.wroblewski.rentsport.domain.equipment.Equipment;
import pl.wroblewski.rentsport.domain.equipment.EquipmentCategory;
import pl.wroblewski.rentsport.domain.equipment.EquipmentId;
import pl.wroblewski.rentsport.domain.rental.Rental;
import pl.wroblewski.rentsport.domain.rental.RentalId;
import pl.wroblewski.rentsport.domain.rental.RentalPeriod;

class RentalEligibilityRuleTest {

    private static final LocalDate TODAY = LocalDate.of(2026, 11, 10);
    private static final Customer CUSTOMER = new Customer(new CustomerId("K-1"), "Jan Kowalski");
    private final RentalEligibilityRule rules = EligibilityRules.standard();

    private static Equipment bike(String id) {
        return new Equipment(new EquipmentId(id), "Kross", EquipmentCategory.BIKE, Money.of(45));
    }

    private static Rental activeRental(String id, LocalDate start, int days) {
        return Rental.open(new RentalId(id), CUSTOMER.id(), List.of(bike("ROW-" + id)), RentalPeriod.startingOn(start, days));
    }

    @Test
    void customerWithoutRentalsAndAvailableEquipmentPassesWholeChain() {
        RentalRequest request = new RentalRequest(CUSTOMER, List.of(), List.of(bike("ROW-1")), TODAY);

        assertDoesNotThrow(() -> rules.check(request));
    }

    @Test
    void activeRentalLimitBlocksThirdRental() {
        List<Rental> active = List.of(activeRental("W-1", TODAY, 3), activeRental("W-2", TODAY, 3));

        assertThrows(BusinessRuleViolationException.class,
                () -> rules.check(new RentalRequest(CUSTOMER, active, List.of(bike("ROW-1")), TODAY)));
    }

    @Test
    void overdueRentalBlocksNewRental() {
        List<Rental> active = List.of(activeRental("W-1", TODAY.minusDays(5), 2));

        BusinessRuleViolationException ex = assertThrows(BusinessRuleViolationException.class,
                () -> rules.check(new RentalRequest(CUSTOMER, active, List.of(bike("ROW-1")), TODAY)));
        assertTrue(ex.getMessage().contains("W-1"));
    }

    @Test
    void equipmentInServiceBlocksRental() {
        Equipment bike = bike("ROW-1");
        bike.sendToService();

        assertThrows(BusinessRuleViolationException.class,
                () -> rules.check(new RentalRequest(CUSTOMER, List.of(), List.of(bike), TODAY)));
    }

    @Test
    void customLimitCanBeConfigured() {
        RentalEligibilityRule singleRental = RentalEligibilityRule.chain(new ActiveRentalLimitRule(1));
        List<Rental> active = List.of(activeRental("W-1", TODAY, 3));

        assertThrows(BusinessRuleViolationException.class,
                () -> singleRental.check(new RentalRequest(CUSTOMER, active, List.of(), TODAY)));
    }
}
