package pl.wroblewski.rentsport.infrastructure.persistence;

import pl.wroblewski.rentsport.domain.customer.Customer;
import pl.wroblewski.rentsport.domain.customer.CustomerId;
import pl.wroblewski.rentsport.domain.customer.CustomerRepository;

public class InMemoryCustomerRepository extends InMemoryRepository<Customer, CustomerId>
        implements CustomerRepository {

    @Override
    public CustomerId nextId() {
        return new CustomerId("K-" + nextSequence());
    }
}
