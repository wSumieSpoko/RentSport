package pl.wroblewski.rentsport.domain.customer;

import java.util.Objects;
import pl.wroblewski.rentsport.domain.common.Entity;
import pl.wroblewski.rentsport.domain.common.InvalidValueException;

/**
 * Klient wypożyczalni. Po {@value #LOYALTY_THRESHOLD} zakończonych wypożyczeniach
 * staje się stałym klientem.
 */
public class Customer implements Entity<CustomerId> {

    public static final int LOYALTY_THRESHOLD = 5;
    private static final int MIN_NAME_LENGTH = 3;

    private final CustomerId id;
    private final String fullName;
    private int completedRentals;

    public Customer(CustomerId id, String fullName) {
        this(id, fullName, 0);
    }

    public Customer(CustomerId id, String fullName, int completedRentals) {
        if (fullName == null || fullName.strip().length() < MIN_NAME_LENGTH) {
            throw new InvalidValueException("Imię i nazwisko klienta musi mieć co najmniej " + MIN_NAME_LENGTH + " znaki");
        }
        if (completedRentals < 0) {
            throw new InvalidValueException("Liczba zakończonych wypożyczeń nie może być ujemna");
        }
        this.id = Objects.requireNonNull(id, "id");
        this.fullName = fullName.strip();
        this.completedRentals = completedRentals;
    }

    public void recordCompletedRental() {
        completedRentals++;
    }

    public boolean isLoyal() {
        return completedRentals >= LOYALTY_THRESHOLD;
    }

    @Override
    public CustomerId id() {
        return id;
    }

    public String fullName() {
        return fullName;
    }

    public int completedRentals() {
        return completedRentals;
    }

    @Override
    public boolean equals(Object o) {
        return o instanceof Customer other && id.equals(other.id);
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }
}
