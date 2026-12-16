package pl.wroblewski.rentsport.application;

import java.time.LocalDate;
import java.util.List;
import pl.wroblewski.rentsport.domain.customer.Customer;
import pl.wroblewski.rentsport.domain.customer.CustomerId;
import pl.wroblewski.rentsport.domain.customer.CustomerRepository;
import pl.wroblewski.rentsport.domain.equipment.Equipment;
import pl.wroblewski.rentsport.domain.equipment.EquipmentId;
import pl.wroblewski.rentsport.domain.equipment.EquipmentRepository;
import pl.wroblewski.rentsport.domain.event.DomainEventPublisher;
import pl.wroblewski.rentsport.domain.event.EquipmentRented;
import pl.wroblewski.rentsport.domain.event.RentalExtended;
import pl.wroblewski.rentsport.domain.event.RentalReturned;
import pl.wroblewski.rentsport.domain.rental.PriceCalculator;
import pl.wroblewski.rentsport.domain.rental.Rental;
import pl.wroblewski.rentsport.domain.rental.RentalCharge;
import pl.wroblewski.rentsport.domain.rental.RentalId;
import pl.wroblewski.rentsport.domain.rental.RentalPeriod;
import pl.wroblewski.rentsport.domain.rental.RentalRepository;
import pl.wroblewski.rentsport.domain.rental.eligibility.RentalEligibilityRule;
import pl.wroblewski.rentsport.domain.rental.eligibility.RentalRequest;

/**
 * Przypadki użycia: wypożyczenie, zwrot z rozliczeniem i przedłużenie wypożyczenia.
 */
public class RentalService {

    private final RentalRepository rentals;
    private final EquipmentRepository equipmentRepository;
    private final CustomerRepository customers;
    private final PriceCalculator priceCalculator;
    private final RentalEligibilityRule eligibility;
    private final DomainEventPublisher events;
    private final DateProvider dates;

    public RentalService(RentalRepository rentals, EquipmentRepository equipmentRepository, CustomerRepository customers,
                         PriceCalculator priceCalculator, RentalEligibilityRule eligibility,
                         DomainEventPublisher events, DateProvider dates) {
        this.rentals = rentals;
        this.equipmentRepository = equipmentRepository;
        this.customers = customers;
        this.priceCalculator = priceCalculator;
        this.eligibility = eligibility;
        this.events = events;
        this.dates = dates;
    }

    public Rental rent(CustomerId customerId, List<EquipmentId> equipmentIds, int days) {
        Customer customer = findCustomer(customerId);
        LocalDate today = dates.today();
        List<Equipment> equipment = equipmentIds.stream().map(this::findEquipment).toList();
        eligibility.check(new RentalRequest(customer, rentals.findActiveByCustomer(customerId), equipment, today));

        Rental rental = Rental.open(rentals.nextId(), customerId, equipment, RentalPeriod.startingOn(today, days));
        for (Equipment item : equipment) {
            item.rentOut();
            equipmentRepository.save(item);
        }
        rentals.save(rental);
        events.publish(new EquipmentRented(rental.id(), customerId, rental.equipmentIds(), today));
        return rental;
    }

    public RentalCharge returnRental(RentalId rentalId) {
        Rental rental = findRental(rentalId);
        Customer customer = findCustomer(rental.customerId());
        LocalDate today = dates.today();
        rental.markReturned(today);
        RentalCharge charge = priceCalculator.calculate(rental, customer, today);
        for (EquipmentId id : rental.equipmentIds()) {
            Equipment item = findEquipment(id);
            item.giveBack();
            equipmentRepository.save(item);
        }
        customer.recordCompletedRental();
        customers.save(customer);
        rentals.save(rental);
        events.publish(new RentalReturned(rentalId, charge.total(), rental.period().overdueDays(today), today));
        return charge;
    }

    public Rental extend(RentalId rentalId, int additionalDays) {
        Rental rental = findRental(rentalId);
        LocalDate today = dates.today();
        rental.extend(additionalDays, today);
        rentals.save(rental);
        events.publish(new RentalExtended(rentalId, rental.period().plannedEnd(), today));
        return rental;
    }

    public List<Rental> activeRentals() {
        return rentals.findAll().stream().filter(Rental::isActive).toList();
    }

    private Customer findCustomer(CustomerId id) {
        return customers.findById(id).orElseThrow(() -> new NotFoundException("klient", id));
    }

    private Equipment findEquipment(EquipmentId id) {
        return equipmentRepository.findById(id).orElseThrow(() -> new NotFoundException("sprzęt", id));
    }

    private Rental findRental(RentalId id) {
        return rentals.findById(id).orElseThrow(() -> new NotFoundException("wypożyczenie", id));
    }
}
