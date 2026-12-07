package pl.wroblewski.rentsport.domain.customer;

import pl.wroblewski.rentsport.domain.common.InvalidValueException;

/**
 * Identyfikator klienta wypożyczalni, np. "K-1".
 */
public record CustomerId(String value) {

    public CustomerId {
        if (value == null || value.isBlank()) {
            throw new InvalidValueException("Identyfikator klienta nie może być pusty");
        }
        value = value.strip().toUpperCase();
    }

    @Override
    public String toString() {
        return value;
    }
}
