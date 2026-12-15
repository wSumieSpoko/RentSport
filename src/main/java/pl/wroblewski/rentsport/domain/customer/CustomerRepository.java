package pl.wroblewski.rentsport.domain.customer;

import pl.wroblewski.rentsport.domain.common.Repository;

/**
 * Kolekcja klientów wypożyczalni.
 */
public interface CustomerRepository extends Repository<Customer, CustomerId> {

    CustomerId nextId();
}
