package pl.wroblewski.rentsport.domain.rental.eligibility;

import java.time.LocalDate;
import java.util.List;
import java.util.Objects;
import pl.wroblewski.rentsport.domain.customer.Customer;
import pl.wroblewski.rentsport.domain.equipment.Equipment;
import pl.wroblewski.rentsport.domain.rental.Rental;

/**
 * Dane wniosku o wypożyczenie sprawdzane przez łańcuch reguł.
 */
public record RentalRequest(Customer customer, List<Rental> activeRentals, List<Equipment> equipment, LocalDate today) {

    public RentalRequest {
        Objects.requireNonNull(customer, "customer");
        Objects.requireNonNull(today, "today");
        activeRentals = List.copyOf(activeRentals);
        equipment = List.copyOf(equipment);
    }
}
