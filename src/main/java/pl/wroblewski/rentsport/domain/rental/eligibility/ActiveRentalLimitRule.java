package pl.wroblewski.rentsport.domain.rental.eligibility;

import pl.wroblewski.rentsport.domain.common.BusinessRuleViolationException;

/**
 * Klient może mieć jednocześnie ograniczoną liczbę aktywnych wypożyczeń.
 */
public class ActiveRentalLimitRule extends RentalEligibilityRule {

    public static final int DEFAULT_LIMIT = 2;

    private final int limit;

    public ActiveRentalLimitRule(int limit) {
        this.limit = limit;
    }

    @Override
    protected void verify(RentalRequest request) {
        if (request.activeRentals().size() >= limit) {
            throw new BusinessRuleViolationException(
                    "Klient " + request.customer().id() + " ma już " + limit + " aktywne wypożyczenia");
        }
    }
}
