package pl.wroblewski.rentsport.ui;

import java.io.BufferedReader;
import java.io.PrintStream;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.IntConsumer;
import java.util.function.Supplier;
import pl.wroblewski.rentsport.application.CustomerService;
import pl.wroblewski.rentsport.application.DateProvider;
import pl.wroblewski.rentsport.application.EquipmentService;
import pl.wroblewski.rentsport.application.RentalService;
import pl.wroblewski.rentsport.domain.common.DomainException;
import pl.wroblewski.rentsport.domain.customer.Customer;
import pl.wroblewski.rentsport.domain.customer.CustomerId;
import pl.wroblewski.rentsport.domain.equipment.Equipment;
import pl.wroblewski.rentsport.domain.equipment.EquipmentCategory;
import pl.wroblewski.rentsport.domain.equipment.EquipmentId;
import pl.wroblewski.rentsport.domain.rental.Rental;
import pl.wroblewski.rentsport.domain.rental.RentalCharge;
import pl.wroblewski.rentsport.domain.rental.RentalId;

/**
 * Konsolowy interfejs wypożyczalni. Każda pozycja menu wywołuje jeden przypadek użycia.
 */
public class ConsoleApp {

    private record MenuOption(String label, Runnable action) {
    }

    private final RentalService rentals;
    private final EquipmentService equipment;
    private final CustomerService customers;
    private final DateProvider dates;
    private final IntConsumer dateShifter;
    private final Supplier<List<String>> activityLog;
    private final ConsoleInput input;
    private final PrintStream out;
    private final Map<Integer, MenuOption> menu = new LinkedHashMap<>();

    public ConsoleApp(RentalService rentals, EquipmentService equipment, CustomerService customers, DateProvider dates,
                      IntConsumer dateShifter, Supplier<List<String>> activityLog, BufferedReader in, PrintStream out) {
        this.rentals = rentals;
        this.equipment = equipment;
        this.customers = customers;
        this.dates = dates;
        this.dateShifter = dateShifter;
        this.activityLog = activityLog;
        this.input = new ConsoleInput(in, out);
        this.out = out;
        menu.put(1, new MenuOption("Lista sprzętu", this::listEquipment));
        menu.put(2, new MenuOption("Lista klientów", this::listCustomers));
        menu.put(3, new MenuOption("Dodaj klienta", this::addCustomer));
        menu.put(4, new MenuOption("Dodaj sprzęt", this::addEquipment));
        menu.put(5, new MenuOption("Wypożycz sprzęt", this::rent));
        menu.put(6, new MenuOption("Zwróć sprzęt i rozlicz", this::giveBack));
        menu.put(7, new MenuOption("Przedłuż wypożyczenie", this::extend));
        menu.put(8, new MenuOption("Aktywne wypożyczenia", this::listActiveRentals));
        menu.put(9, new MenuOption("Serwis sprzętu", this::service));
        menu.put(10, new MenuOption("Dziennik zdarzeń", () -> printAll(activityLog.get(), "brak zdarzeń")));
        menu.put(11, new MenuOption("Przesuń datę (symulacja)", () -> dateShifter.accept(input.readInt("Ile dni? ", 1, 30))));
    }

    public void run() {
        try {
            while (true) {
                out.println();
                out.println("=== RentSport | data: " + dates.today() + " ===");
                menu.forEach((key, option) -> out.println(key + ". " + option.label()));
                out.println("0. Wyjście");
                int choice = input.readInt("> ", 0, menu.size());
                if (choice == 0) {
                    break;
                }
                execute(menu.get(choice));
            }
        } catch (ConsoleInput.InputClosedException e) {
            out.println();
        }
        out.println("Do zobaczenia!");
    }

    private void execute(MenuOption option) {
        try {
            option.action().run();
        } catch (DomainException e) {
            out.println("BŁĄD: " + e.getMessage());
        }
    }

    private void listEquipment() {
        for (Equipment e : equipment.allEquipment()) {
            out.printf("  %-6s %-22s %-10s %10s/dzień  %s%n", e.id(), e.name(), e.category().label(), e.dailyRate(), e.status().label());
        }
    }

    private void listCustomers() {
        for (Customer c : customers.allCustomers()) {
            out.printf("  %-5s %-22s wypożyczeń: %d%s%n", c.id(), c.fullName(), c.completedRentals(), c.isLoyal() ? "  [stały klient]" : "");
        }
    }

    private void addCustomer() {
        Customer customer = customers.register(input.readText("Imię i nazwisko: "));
        out.println("Zarejestrowano klienta " + customer.id());
    }

    private void addEquipment() {
        EquipmentCategory category = input.readChoice("Kategoria: ", EquipmentCategory.values(), EquipmentCategory::label);
        String name = input.readText("Nazwa: ");
        Equipment added = equipment.addEquipment(category, name, input.readOptionalMoney("Stawka dzienna (Enter = domyślna): "));
        out.println("Dodano " + added.id() + " ze stawką " + added.dailyRate());
    }

    private void rent() {
        CustomerId customerId = new CustomerId(input.readText("Id klienta: "));
        List<EquipmentId> ids = input.readList("Id sprzętu (po przecinku): ").stream().map(EquipmentId::new).toList();
        int days = input.readInt("Liczba dni: ", 1, 60);
        Rental rental = rentals.rent(customerId, ids, days);
        out.println("Utworzono wypożyczenie " + rental.id() + ", zwrot do " + rental.period().plannedEnd());
    }

    private void giveBack() {
        RentalCharge charge = rentals.returnRental(new RentalId(input.readText("Id wypożyczenia: ")));
        out.println("Opłata podstawowa: " + charge.baseFee());
        out.println("Rabat:             -" + charge.discount());
        out.println("Kara za zwłokę:    +" + charge.lateFee());
        out.println("DO ZAPŁATY:        " + charge.total());
    }

    private void extend() {
        RentalId id = new RentalId(input.readText("Id wypożyczenia: "));
        Rental rental = rentals.extend(id, input.readInt("O ile dni? ", 1, 60));
        out.println("Nowy termin zwrotu: " + rental.period().plannedEnd());
    }

    private void printAll(List<String> lines, String emptyMessage) {
        if (lines.isEmpty()) {
            out.println("  (" + emptyMessage + ")");
        }
        lines.forEach(line -> out.println("  " + line));
    }

    private void listActiveRentals() {
        if (rentals.activeRentals().isEmpty()) {
            out.println("  (brak aktywnych wypożyczeń)");
        }
        for (Rental r : rentals.activeRentals()) {
            String overdue = r.isOverdueOn(dates.today()) ? "  [PO TERMINIE]" : "";
            out.printf("  %-5s klient %-5s sprzęt %s  zwrot do %s%s%n", r.id(), r.customerId(), r.equipmentIds(), r.period().plannedEnd(), overdue);
        }
    }

    private void service() {
        EquipmentId id = new EquipmentId(input.readText("Id sprzętu: "));
        if (input.readInt("1 - wyślij do serwisu, 2 - przyjmij z serwisu: ", 1, 2) == 1) {
            equipment.sendToService(id);
        } else {
            equipment.returnFromService(id);
        }
        out.println("Zmieniono stan sprzętu " + id);
    }
}
