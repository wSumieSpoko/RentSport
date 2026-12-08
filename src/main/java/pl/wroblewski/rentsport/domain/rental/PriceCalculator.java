package pl.wroblewski.rentsport.domain.rental;

import java.time.LocalDate;
import pl.wroblewski.rentsport.domain.common.Money;
import pl.wroblewski.rentsport.domain.customer.Customer;

/**
 * Oblicza należność za wypożyczenie przy zwrocie sprzętu.
 */
public class PriceCalculator {

    public RentalCharge calculate(Rental rental, Customer customer, LocalDate returnDate) {
        long days = rental.period().days();
        Money baseFee = rental.dailyTotal().times(days);

        int discountPercent = 0;
        if (customer.isLoyal()) {
            discountPercent = 10;
        }
        if (days >= 7) {
            if (discountPercent < 15) {
                discountPercent = 15;
            }
        }
        Money discount = baseFee.percent(discountPercent);

        Money lateFee = Money.ZERO;
        long overdueDays = rental.period().overdueDays(returnDate);
        if (overdueDays > 0) {
            lateFee = rental.dailyTotal().times(overdueDays).percent(150);
        }
        return new RentalCharge(baseFee, discount, lateFee);
    }
}
