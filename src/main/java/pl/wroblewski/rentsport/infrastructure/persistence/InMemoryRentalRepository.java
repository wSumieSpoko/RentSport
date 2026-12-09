package pl.wroblewski.rentsport.infrastructure.persistence;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import pl.wroblewski.rentsport.domain.customer.CustomerId;
import pl.wroblewski.rentsport.domain.rental.Rental;
import pl.wroblewski.rentsport.domain.rental.RentalId;
import pl.wroblewski.rentsport.domain.rental.RentalRepository;

public class InMemoryRentalRepository implements RentalRepository {

    private final Map<RentalId, Rental> store = new LinkedHashMap<>();
    private long sequence;

    @Override
    public RentalId nextId() {
        sequence++;
        return new RentalId("W-" + sequence);
    }

    @Override
    public void save(Rental rental) {
        store.put(rental.id(), rental);
    }

    @Override
    public Optional<Rental> findById(RentalId id) {
        return Optional.ofNullable(store.get(id));
    }

    @Override
    public List<Rental> findAll() {
        return List.copyOf(store.values());
    }

    @Override
    public List<Rental> findActiveByCustomer(CustomerId customerId) {
        List<Rental> result = new ArrayList<>();
        for (Rental rental : store.values()) {
            if (rental.isActive() && rental.customerId().equals(customerId)) {
                result.add(rental);
            }
        }
        return result;
    }
}
