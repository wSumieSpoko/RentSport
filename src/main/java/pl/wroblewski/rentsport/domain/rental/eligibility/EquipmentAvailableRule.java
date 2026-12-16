package pl.wroblewski.rentsport.domain.rental.eligibility;

import pl.wroblewski.rentsport.domain.common.BusinessRuleViolationException;
import pl.wroblewski.rentsport.domain.equipment.Equipment;

/**
 * Wypożyczyć można wyłącznie sprzęt w stanie "dostępny".
 */
public class EquipmentAvailableRule extends RentalEligibilityRule {

    @Override
    protected void verify(RentalRequest request) {
        for (Equipment equipment : request.equipment()) {
            if (!equipment.isAvailable()) {
                throw new BusinessRuleViolationException(
                        "Sprzęt " + equipment.id() + " jest niedostępny (" + equipment.status().label() + ")");
            }
        }
    }
}
