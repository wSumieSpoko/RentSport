package pl.wroblewski.rentsport.application;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;
import pl.wroblewski.rentsport.domain.common.InvalidValueException;
import pl.wroblewski.rentsport.domain.customer.Customer;
import pl.wroblewski.rentsport.domain.customer.CustomerId;
import pl.wroblewski.rentsport.infrastructure.persistence.InMemoryCustomerRepository;

class CustomerServiceTest {

    private final CustomerService service = new CustomerService(new InMemoryCustomerRepository());

    @Test
    void registeredCustomerGetsNextIdentifier() {
        service.register("Anna Nowak");
        Customer second = service.register("Jan Kowalski");

        assertEquals(new CustomerId("K-2"), second.id());
        assertEquals(2, service.allCustomers().size());
    }

    @Test
    void customerWithTooShortNameIsRejected() {
        assertThrows(InvalidValueException.class, () -> service.register("Al"));
    }
}
