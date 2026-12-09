package pl.wroblewski.rentsport.domain.rental;

import java.util.List;
import java.util.Optional;
import pl.wroblewski.rentsport.domain.customer.CustomerId;

/**
 * Kolekcja wypożyczeń.
 */
public interface RentalRepository {

    RentalId nextId();

    void save(Rental rental);

    Optional<Rental> findById(RentalId id);

    List<Rental> findAll();

    List<Rental> findActiveByCustomer(CustomerId customerId);
}
