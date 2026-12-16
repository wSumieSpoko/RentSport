package pl.wroblewski.rentsport.application;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import pl.wroblewski.rentsport.domain.common.BusinessRuleViolationException;
import pl.wroblewski.rentsport.domain.common.Money;
import pl.wroblewski.rentsport.domain.customer.Customer;
import pl.wroblewski.rentsport.domain.customer.CustomerId;
import pl.wroblewski.rentsport.domain.equipment.Equipment;
import pl.wroblewski.rentsport.domain.equipment.EquipmentCategory;
import pl.wroblewski.rentsport.domain.equipment.EquipmentId;
import pl.wroblewski.rentsport.domain.equipment.EquipmentStatus;
import pl.wroblewski.rentsport.domain.event.DomainEvent;
import pl.wroblewski.rentsport.domain.event.DomainEventPublisher;
import pl.wroblewski.rentsport.domain.rental.PriceCalculator;
import pl.wroblewski.rentsport.domain.rental.Rental;
import pl.wroblewski.rentsport.domain.rental.RentalCharge;
import pl.wroblewski.rentsport.domain.rental.eligibility.EligibilityRules;
import pl.wroblewski.rentsport.infrastructure.persistence.InMemoryCustomerRepository;
import pl.wroblewski.rentsport.infrastructure.persistence.InMemoryEquipmentRepository;
import pl.wroblewski.rentsport.infrastructure.persistence.InMemoryRentalRepository;

class RentalServiceTest {

    private static final CustomerId JAN = new CustomerId("K-1");
    private static final EquipmentId SKIS = new EquipmentId("NAR-1");
    private static final EquipmentId BIKE = new EquipmentId("ROW-1");
    private static final EquipmentId KAYAK = new EquipmentId("KAJ-1");

    private final InMemoryEquipmentRepository equipment = new InMemoryEquipmentRepository();
    private final List<DomainEvent> publishedEvents = new ArrayList<>();
    private LocalDate today = LocalDate.of(2026, 11, 2);
    private RentalService service;

    @BeforeEach
    void setUp() {
        InMemoryCustomerRepository customers = new InMemoryCustomerRepository();
        customers.save(new Customer(JAN, "Jan Kowalski"));
        equipment.save(new Equipment(SKIS, "Atomic Redster", EquipmentCategory.SKIS, Money.of(60)));
        equipment.save(new Equipment(BIKE, "Kross Level", EquipmentCategory.BIKE, Money.of(45)));
        equipment.save(new Equipment(KAYAK, "Prijon Yukon", EquipmentCategory.KAYAK, Money.of(80)));
        DomainEventPublisher publisher = new DomainEventPublisher();
        publisher.subscribe(publishedEvents::add);
        service = new RentalService(new InMemoryRentalRepository(), equipment, customers,
                new PriceCalculator(), EligibilityRules.standard(), publisher, () -> today);
    }

    @Test
    void rentingMarksEquipmentAsRentedAndPublishesEvent() {
        Rental rental = service.rent(JAN, List.of(SKIS), 3);

        assertTrue(rental.isActive());
        assertEquals(EquipmentStatus.RENTED, equipment.findById(SKIS).orElseThrow().status());
        assertEquals(1, publishedEvents.size());
    }

    @Test
    void customerCannotHaveMoreThanTwoActiveRentals() {
        service.rent(JAN, List.of(SKIS), 3);
        service.rent(JAN, List.of(BIKE), 3);

        assertThrows(BusinessRuleViolationException.class, () -> service.rent(JAN, List.of(KAYAK), 3));
    }

    @Test
    void unavailableEquipmentCannotBeRented() {
        equipment.findById(KAYAK).orElseThrow().sendToService();

        assertThrows(BusinessRuleViolationException.class, () -> service.rent(JAN, List.of(KAYAK), 2));
    }

    @Test
    void customerWithOverdueRentalCannotRentMore() {
        service.rent(JAN, List.of(SKIS), 2);
        today = today.plusDays(3);

        assertThrows(BusinessRuleViolationException.class, () -> service.rent(JAN, List.of(BIKE), 1));
    }

    @Test
    void unknownCustomerIsReported() {
        assertThrows(NotFoundException.class, () -> service.rent(new CustomerId("K-404"), List.of(SKIS), 1));
    }

    @Test
    void returnSettlesChargeAndReleasesEquipment() {
        Rental rental = service.rent(JAN, List.of(SKIS, BIKE), 2);
        today = today.plusDays(3);

        RentalCharge charge = service.returnRental(rental.id());

        assertEquals(Money.of(210), charge.baseFee());
        assertEquals(Money.of("157.50"), charge.lateFee());
        assertEquals(EquipmentStatus.AVAILABLE, equipment.findById(SKIS).orElseThrow().status());
        assertTrue(service.activeRentals().isEmpty());
    }

    @Test
    void extendingMovesPlannedEnd() {
        Rental rental = service.rent(JAN, List.of(SKIS), 2);

        service.extend(rental.id(), 3);

        assertEquals(today.plusDays(5), rental.period().plannedEnd());
    }
}
