package pl.wroblewski.rentsport.infrastructure.persistence;

import java.util.List;
import pl.wroblewski.rentsport.domain.customer.CustomerId;
import pl.wroblewski.rentsport.domain.rental.Rental;
import pl.wroblewski.rentsport.domain.rental.RentalId;
import pl.wroblewski.rentsport.domain.rental.RentalRepository;

public class InMemoryRentalRepository extends InMemoryRepository<Rental, RentalId> implements RentalRepository {

    @Override
    public RentalId nextId() {
        return new RentalId("W-" + nextSequence());
    }

    @Override
    public List<Rental> findActiveByCustomer(CustomerId customerId) {
        return findAllMatching(rental -> rental.isActive() && rental.customerId().equals(customerId));
    }
}
