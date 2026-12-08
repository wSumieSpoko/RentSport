package pl.wroblewski.rentsport.domain.rental;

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

class PriceCalculatorTest {

    private static final LocalDate START = LocalDate.of(2026, 11, 2);
    private static final Customer REGULAR = new Customer(new CustomerId("K-1"), "Jan Kowalski", 0);
    private static final Customer LOYAL = new Customer(new CustomerId("K-2"), "Anna Nowak", 5);

    private final PriceCalculator calculator = new PriceCalculator();

    private static Rental rentalFor(int days) {
        Equipment skis = new Equipment(new EquipmentId("NAR-1"), "Atomic", EquipmentCategory.SKIS, Money.of(60));
        return Rental.open(new RentalId("W-1"), new CustomerId("K-1"), List.of(skis), RentalPeriod.startingOn(START, days));
    }

    @Test
    void regularCustomerPaysDailyRateTimesDaysWithoutDiscount() {
        RentalCharge charge = calculator.calculate(rentalFor(3), REGULAR, START.plusDays(3));

        assertEquals(Money.of(180), charge.baseFee());
        assertEquals(Money.ZERO, charge.discount());
        assertEquals(Money.of(180), charge.total());
    }

    @Test
    void loyalCustomerGetsTenPercentDiscount() {
        RentalCharge charge = calculator.calculate(rentalFor(3), LOYAL, START.plusDays(3));

        assertEquals(Money.of(18), charge.discount());
        assertEquals(Money.of(162), charge.total());
    }

    @Test
    void rentalOfSevenDaysOrMoreGetsFifteenPercentDiscount() {
        RentalCharge charge = calculator.calculate(rentalFor(7), REGULAR, START.plusDays(7));

        assertEquals(Money.of(63), charge.discount());
    }

    @Test
    void discountsDoNotAccumulateOnlyTheHighestApplies() {
        RentalCharge charge = calculator.calculate(rentalFor(7), LOYAL, START.plusDays(7));

        assertEquals(Money.of(63), charge.discount());
        assertEquals(Money.of(357), charge.total());
    }

    @Test
    void lateReturnAddsOneHundredFiftyPercentOfDailyRatePerOverdueDay() {
        RentalCharge charge = calculator.calculate(rentalFor(3), REGULAR, START.plusDays(5));

        assertEquals(Money.of(180), charge.lateFee());
        assertEquals(Money.of(360), charge.total());
    }

    @Test
    void earlyReturnDoesNotReduceBaseFee() {
        RentalCharge charge = calculator.calculate(rentalFor(3), REGULAR, START.plusDays(1));

        assertEquals(Money.of(180), charge.total());
        assertEquals(Money.ZERO, charge.lateFee());
    }
}
