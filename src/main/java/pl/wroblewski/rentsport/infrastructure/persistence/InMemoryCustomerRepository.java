package pl.wroblewski.rentsport.infrastructure.persistence;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import pl.wroblewski.rentsport.domain.customer.Customer;
import pl.wroblewski.rentsport.domain.customer.CustomerId;
import pl.wroblewski.rentsport.domain.customer.CustomerRepository;

public class InMemoryCustomerRepository implements CustomerRepository {

    private final Map<CustomerId, Customer> store = new LinkedHashMap<>();
    private long sequence;

    @Override
    public CustomerId nextId() {
        sequence++;
        return new CustomerId("K-" + sequence);
    }

    @Override
    public void save(Customer customer) {
        store.put(customer.id(), customer);
    }

    @Override
    public Optional<Customer> findById(CustomerId id) {
        return Optional.ofNullable(store.get(id));
    }

    @Override
    public List<Customer> findAll() {
        return List.copyOf(store.values());
    }
}
