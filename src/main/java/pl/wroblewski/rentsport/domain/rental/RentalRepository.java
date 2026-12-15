package pl.wroblewski.rentsport.domain.rental;

import java.util.List;
import pl.wroblewski.rentsport.domain.common.Repository;
import pl.wroblewski.rentsport.domain.customer.CustomerId;

/**
 * Kolekcja wypożyczeń.
 */
public interface RentalRepository extends Repository<Rental, RentalId> {

    RentalId nextId();

    List<Rental> findActiveByCustomer(CustomerId customerId);
}
