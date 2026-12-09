package pl.wroblewski.rentsport.domain.customer;

import java.util.List;
import java.util.Optional;

/**
 * Kolekcja klientów wypożyczalni.
 */
public interface CustomerRepository {

    CustomerId nextId();

    void save(Customer customer);

    Optional<Customer> findById(CustomerId id);

    List<Customer> findAll();
}
