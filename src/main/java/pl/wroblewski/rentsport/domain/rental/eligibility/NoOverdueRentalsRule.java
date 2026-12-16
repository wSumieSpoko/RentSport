package pl.wroblewski.rentsport.domain.rental.eligibility;

import pl.wroblewski.rentsport.domain.common.BusinessRuleViolationException;
import pl.wroblewski.rentsport.domain.rental.Rental;

/**
 * Klient zalegający ze zwrotem nie może wypożyczyć kolejnego sprzętu.
 */
public class NoOverdueRentalsRule extends RentalEligibilityRule {

    @Override
    protected void verify(RentalRequest request) {
        for (Rental rental : request.activeRentals()) {
            if (rental.isOverdueOn(request.today())) {
                throw new BusinessRuleViolationException(
                        "Klient " + request.customer().id() + " nie zwrócił w terminie wypożyczenia " + rental.id());
            }
        }
    }
}
