package pl.wroblewski.rentsport.domain.rental.pricing;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;
import pl.wroblewski.rentsport.domain.common.Money;
import pl.wroblewski.rentsport.domain.customer.Customer;
import pl.wroblewski.rentsport.domain.customer.CustomerId;
import pl.wroblewski.rentsport.domain.equipment.Equipment;
import pl.wroblewski.rentsport.domain.equipment.EquipmentCategory;
import pl.wroblewski.rentsport.domain.equipment.EquipmentId;
import pl.wroblewski.rentsport.domain.rental.PriceCalculator;
import pl.wroblewski.rentsport.domain.rental.Rental;
import pl.wroblewski.rentsport.domain.rental.RentalId;
import pl.wroblewski.rentsport.domain.rental.RentalPeriod;

class DiscountPolicyTest {

    private static final LocalDate START = LocalDate.of(2026, 11, 2);
    private static final Customer NEW_CUSTOMER = new Customer(new CustomerId("K-1"), "Jan Kowalski");

    private static Rental rentalFor(int days) {
        Equipment kayak = new Equipment(new EquipmentId("KAJ-1"), "Prijon", EquipmentCategory.KAYAK, Money.of(80));
        return Rental.open(new RentalId("W-1"), NEW_CUSTOMER.id(), List.of(kayak), RentalPeriod.startingOn(START, days));
    }

    @Test
    void longRentalDiscountAppliesFromSevenDays() {
        LongRentalDiscount policy = new LongRentalDiscount();

        assertEquals(0, policy.discountPercent(rentalFor(6), NEW_CUSTOMER));
        assertEquals(15, policy.discountPercent(rentalFor(7), NEW_CUSTOMER));
    }

    @Test
    void loyalCustomerDiscountDoesNotApplyToNewCustomer() {
        assertEquals(0, new LoyalCustomerDiscount().discountPercent(rentalFor(2), NEW_CUSTOMER));
    }

    @Test
    void calculatorAcceptsNewPolicyWithoutModification() {
        DiscountPolicy weekendPromotion = (rental, customer) -> 20;
        PriceCalculator calculator = new PriceCalculator(List.of(new LongRentalDiscount(), weekendPromotion));

        assertEquals(Money.of(32), calculator.calculate(rentalFor(2), NEW_CUSTOMER, START.plusDays(2)).discount());
    }
}
