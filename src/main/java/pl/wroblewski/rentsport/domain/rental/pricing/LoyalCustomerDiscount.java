package pl.wroblewski.rentsport.domain.rental.pricing;

import pl.wroblewski.rentsport.domain.customer.Customer;
import pl.wroblewski.rentsport.domain.rental.Rental;

/**
 * Rabat 10% dla stałego klienta.
 */
public class LoyalCustomerDiscount implements DiscountPolicy {

    static final int PERCENT = 10;

    @Override
    public int discountPercent(Rental rental, Customer customer) {
        return customer.isLoyal() ? PERCENT : 0;
    }
}
