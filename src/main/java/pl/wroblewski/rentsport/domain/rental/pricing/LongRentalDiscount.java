package pl.wroblewski.rentsport.domain.rental.pricing;

import pl.wroblewski.rentsport.domain.customer.Customer;
import pl.wroblewski.rentsport.domain.rental.Rental;

/**
 * Rabat 15% za wypożyczenie na co najmniej 7 dni.
 */
public class LongRentalDiscount implements DiscountPolicy {

    static final int MIN_DAYS = 7;
    static final int PERCENT = 15;

    @Override
    public int discountPercent(Rental rental, Customer customer) {
        return rental.period().days() >= MIN_DAYS ? PERCENT : 0;
    }
}
