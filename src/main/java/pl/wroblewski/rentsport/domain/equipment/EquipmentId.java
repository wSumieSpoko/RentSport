package pl.wroblewski.rentsport.domain.equipment;

import pl.wroblewski.rentsport.domain.common.InvalidValueException;

/**
 * Identyfikator egzemplarza sprzętu, np. "NAR-1".
 */
public record EquipmentId(String value) {

    public EquipmentId {
        if (value == null || value.isBlank()) {
            throw new InvalidValueException("Identyfikator sprzętu nie może być pusty");
        }
        value = value.strip().toUpperCase();
    }

    @Override
    public String toString() {
        return value;
    }
}
