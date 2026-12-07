package pl.wroblewski.rentsport.domain.customer;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import pl.wroblewski.rentsport.domain.common.InvalidValueException;

class CustomerTest {

    @Test
    void customerBecomesLoyalAfterFifthCompletedRental() {
        Customer customer = new Customer(new CustomerId("K-1"), "Anna Nowak", 4);
        assertFalse(customer.isLoyal());

        customer.recordCompletedRental();

        assertTrue(customer.isLoyal());
        assertEquals(5, customer.completedRentals());
    }

    @Test
    void newCustomerIsNotLoyal() {
        assertFalse(new Customer(new CustomerId("K-2"), "Jan Kowalski").isLoyal());
    }

    @Test
    void customerNameMustHaveAtLeastThreeCharacters() {
        assertThrows(InvalidValueException.class, () -> new Customer(new CustomerId("K-3"), " A "));
    }

    @Test
    void customerIdIsNormalized() {
        assertEquals(new CustomerId("K-7"), new CustomerId(" k-7 "));
    }
}
