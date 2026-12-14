package pl.wroblewski.rentsport.application;

import java.util.List;
import pl.wroblewski.rentsport.domain.customer.Customer;
import pl.wroblewski.rentsport.domain.customer.CustomerRepository;

/**
 * Przypadek użycia: rejestracja klienta wypożyczalni.
 */
public class CustomerService {

    private final CustomerRepository repository;

    public CustomerService(CustomerRepository repository) {
        this.repository = repository;
    }

    public Customer register(String fullName) {
        return register(fullName, 0);
    }

    public Customer register(String fullName, int completedRentals) {
        Customer customer = new Customer(repository.nextId(), fullName, completedRentals);
        repository.save(customer);
        return customer;
    }

    public List<Customer> allCustomers() {
        return repository.findAll();
    }
}
