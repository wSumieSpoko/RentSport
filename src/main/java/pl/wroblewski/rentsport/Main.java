package pl.wroblewski.rentsport;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.time.Clock;
import java.util.Optional;
import pl.wroblewski.rentsport.application.CustomerService;
import pl.wroblewski.rentsport.application.EquipmentService;
import pl.wroblewski.rentsport.application.RentalService;
import pl.wroblewski.rentsport.domain.equipment.EquipmentCategory;
import pl.wroblewski.rentsport.domain.equipment.EquipmentFactory;
import pl.wroblewski.rentsport.domain.event.DomainEventPublisher;
import pl.wroblewski.rentsport.domain.rental.PriceCalculator;
import pl.wroblewski.rentsport.domain.rental.eligibility.EligibilityRules;
import pl.wroblewski.rentsport.infrastructure.event.ActivityLog;
import pl.wroblewski.rentsport.infrastructure.persistence.InMemoryCustomerRepository;
import pl.wroblewski.rentsport.infrastructure.persistence.InMemoryEquipmentRepository;
import pl.wroblewski.rentsport.infrastructure.persistence.InMemoryRentalRepository;
import pl.wroblewski.rentsport.infrastructure.time.AdjustableDateProvider;
import pl.wroblewski.rentsport.ui.ConsoleApp;

/**
 * Punkt wejścia i miejsce ręcznego składania obiektów (composition root) - bez kontenera DI.
 */
public final class Main {

    private Main() {
    }

    public static void main(String[] args) {
        var equipmentRepository = new InMemoryEquipmentRepository();
        var customerRepository = new InMemoryCustomerRepository();
        var dates = new AdjustableDateProvider(Clock.systemDefaultZone());
        var events = new DomainEventPublisher();
        var activityLog = new ActivityLog(50);
        events.subscribe(activityLog);

        var equipmentService = new EquipmentService(equipmentRepository, new EquipmentFactory());
        var customerService = new CustomerService(customerRepository);
        var rentalService = new RentalService(new InMemoryRentalRepository(), equipmentRepository, customerRepository,
                new PriceCalculator(), EligibilityRules.standard(), events, dates);
        seed(equipmentService, customerService);

        var reader = new BufferedReader(new InputStreamReader(System.in));
        new ConsoleApp(rentalService, equipmentService, customerService, dates, dates::moveForward,
                activityLog::entries, reader, System.out).run();
    }

    private static void seed(EquipmentService equipment, CustomerService customers) {
        equipment.addEquipment(EquipmentCategory.SKIS, "Atomic Redster", Optional.empty());
        equipment.addEquipment(EquipmentCategory.SKIS, "Rossignol Experience", Optional.empty());
        equipment.addEquipment(EquipmentCategory.SNOWBOARD, "Burton Custom", Optional.empty());
        equipment.addEquipment(EquipmentCategory.BIKE, "Kross Level", Optional.empty());
        equipment.addEquipment(EquipmentCategory.BIKE, "Trek Marlin", Optional.empty());
        equipment.addEquipment(EquipmentCategory.KAYAK, "Prijon Yukon", Optional.empty());
        customers.register("Anna Nowak", 5);
        customers.register("Jan Kowalski");
        customers.register("Piotr Zieliński", 2);
    }
}
