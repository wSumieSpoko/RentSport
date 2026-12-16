package pl.wroblewski.rentsport.domain.rental.eligibility;

/**
 * Standardowy zestaw reguł dopuszczenia do wypożyczenia.
 */
public final class EligibilityRules {

    private EligibilityRules() {
    }

    public static RentalEligibilityRule standard() {
        return RentalEligibilityRule.chain(
                new ActiveRentalLimitRule(ActiveRentalLimitRule.DEFAULT_LIMIT),
                new NoOverdueRentalsRule(),
                new EquipmentAvailableRule());
    }
}
