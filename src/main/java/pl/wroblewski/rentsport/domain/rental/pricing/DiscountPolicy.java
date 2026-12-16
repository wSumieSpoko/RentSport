package pl.wroblewski.rentsport.domain.rental.pricing;

import pl.wroblewski.rentsport.domain.customer.Customer;
import pl.wroblewski.rentsport.domain.rental.Rental;

/**
 * Strategia rabatowa. Zwraca procent rabatu należny dla wypożyczenia (0, gdy nie przysługuje).
 */
@FunctionalInterface
public interface DiscountPolicy {

    int discountPercent(Rental rental, Customer customer);
}
