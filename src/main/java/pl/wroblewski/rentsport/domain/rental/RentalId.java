package pl.wroblewski.rentsport.domain.rental;

import pl.wroblewski.rentsport.domain.common.InvalidValueException;

/**
 * Identyfikator wypożyczenia, np. "W-1".
 */
public record RentalId(String value) {

    public RentalId {
        if (value == null || value.isBlank()) {
            throw new InvalidValueException("Identyfikator wypożyczenia nie może być pusty");
        }
        value = value.strip().toUpperCase();
    }

    @Override
    public String toString() {
        return value;
    }
}
