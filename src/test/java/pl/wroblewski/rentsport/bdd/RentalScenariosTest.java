package pl.wroblewski.rentsport.bdd;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import pl.wroblewski.rentsport.application.CustomerService;
import pl.wroblewski.rentsport.application.EquipmentService;
import pl.wroblewski.rentsport.application.RentalService;
import pl.wroblewski.rentsport.domain.common.BusinessRuleViolationException;
import pl.wroblewski.rentsport.domain.common.Money;
import pl.wroblewski.rentsport.domain.customer.Customer;
import pl.wroblewski.rentsport.domain.equipment.Equipment;
import pl.wroblewski.rentsport.domain.equipment.EquipmentCategory;
import pl.wroblewski.rentsport.domain.equipment.EquipmentFactory;
import pl.wroblewski.rentsport.domain.equipment.EquipmentStatus;
import pl.wroblewski.rentsport.domain.event.DomainEventPublisher;
import pl.wroblewski.rentsport.domain.rental.PriceCalculator;
import pl.wroblewski.rentsport.domain.rental.Rental;
import pl.wroblewski.rentsport.domain.rental.RentalCharge;
import pl.wroblewski.rentsport.domain.rental.eligibility.EligibilityRules;
import pl.wroblewski.rentsport.infrastructure.persistence.InMemoryCustomerRepository;
import pl.wroblewski.rentsport.infrastructure.persistence.InMemoryEquipmentRepository;
import pl.wroblewski.rentsport.infrastructure.persistence.InMemoryRentalRepository;

/**
 * Scenariusze BDD z dokumentacji (Zakładając / Gdy / Wtedy) zapisane jako testy given / when / then.
 */
@DisplayName("Scenariusze wypożyczalni RentSport")
class RentalScenariosTest {

    private LocalDate today = LocalDate.of(2026, 11, 2);
    private EquipmentService equipment;
    private CustomerService customers;
    private RentalService rentals;

    @BeforeEach
    void setUp() {
        InMemoryEquipmentRepository equipmentRepository = new InMemoryEquipmentRepository();
        InMemoryCustomerRepository customerRepository = new InMemoryCustomerRepository();
        equipment = new EquipmentService(equipmentRepository, new EquipmentFactory());
        customers = new CustomerService(customerRepository);
        rentals = new RentalService(new InMemoryRentalRepository(), equipmentRepository, customerRepository,
                new PriceCalculator(), EligibilityRules.standard(), new DomainEventPublisher(), () -> today);
    }

    @Test
    @DisplayName("Stały klient wypożyczający na tydzień otrzymuje tylko wyższy z rabatów")
    void loyalCustomerRentingForAWeekGetsOnlyTheHigherDiscount() {
        // given
        Customer anna = customers.register("Anna Nowak", 5);
        Equipment skis = equipment.addEquipment(EquipmentCategory.SKIS, "Atomic Redster", Optional.empty());

        // when
        Rental rental = rentals.rent(anna.id(), List.of(skis.id()), 7);
        today = today.plusDays(7);
        RentalCharge charge = rentals.returnRental(rental.id());

        // then
        assertEquals(Money.of(63), charge.discount());
        assertEquals(Money.of(357), charge.total());
    }

    @Test
    @DisplayName("Klient zalegający ze zwrotem nie może wypożyczyć kolejnego sprzętu")
    void customerWithOverdueRentalCannotRentMoreEquipment() {
        // given
        Customer jan = customers.register("Jan Kowalski");
        Equipment bike = equipment.addEquipment(EquipmentCategory.BIKE, "Kross Level", Optional.empty());
        Equipment kayak = equipment.addEquipment(EquipmentCategory.KAYAK, "Prijon Yukon", Optional.empty());
        rentals.rent(jan.id(), List.of(bike.id()), 2);
        today = today.plusDays(3);

        // when
        BusinessRuleViolationException refusal = assertThrows(BusinessRuleViolationException.class,
                () -> rentals.rent(jan.id(), List.of(kayak.id()), 1));

        // then
        assertTrue(refusal.getMessage().contains("nie zwrócił w terminie"));
        assertEquals(EquipmentStatus.AVAILABLE, kayak.status());
    }

    @Test
    @DisplayName("Zwrot po terminie nalicza karę 150% stawki dziennej za każdy dzień zwłoki")
    void lateReturnChargesPenaltyForEachOverdueDay() {
        // given
        Customer jan = customers.register("Jan Kowalski");
        Equipment snowboard = equipment.addEquipment(EquipmentCategory.SNOWBOARD, "Burton Custom", Optional.empty());
        Rental rental = rentals.rent(jan.id(), List.of(snowboard.id()), 3);

        // when
        today = today.plusDays(5);
        RentalCharge charge = rentals.returnRental(rental.id());

        // then
        assertEquals(Money.of(210), charge.lateFee());
        assertEquals(Money.of(420), charge.total());
        assertEquals(EquipmentStatus.AVAILABLE, snowboard.status());
    }

    @Test
    @DisplayName("Przedłużenie, po którym wypożyczenie trwałoby ponad 21 dni, jest odrzucane")
    void extensionBeyondTwentyOneDaysIsRejected() {
        // given
        Customer jan = customers.register("Jan Kowalski");
        Equipment bike = equipment.addEquipment(EquipmentCategory.BIKE, "Trek Marlin", Optional.empty());
        Rental rental = rentals.rent(jan.id(), List.of(bike.id()), 14);
        LocalDate plannedEnd = rental.period().plannedEnd();
        today = today.plusDays(5);

        // when
        assertThrows(BusinessRuleViolationException.class, () -> rentals.extend(rental.id(), 8));

        // then
        assertEquals(plannedEnd, rental.period().plannedEnd());
    }
}
