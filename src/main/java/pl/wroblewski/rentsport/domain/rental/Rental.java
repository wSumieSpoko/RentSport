package pl.wroblewski.rentsport.domain.rental;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import pl.wroblewski.rentsport.domain.common.BusinessRuleViolationException;
import pl.wroblewski.rentsport.domain.common.Entity;
import pl.wroblewski.rentsport.domain.common.InvalidStateTransitionException;
import pl.wroblewski.rentsport.domain.common.Money;
import pl.wroblewski.rentsport.domain.customer.CustomerId;
import pl.wroblewski.rentsport.domain.equipment.Equipment;
import pl.wroblewski.rentsport.domain.equipment.EquipmentId;

/**
 * Agregat wypożyczenia. Jedyny punkt zmiany pozycji, okresu i stanu wypożyczenia -
 * reguł nie da się obejść z zewnątrz, bo pola są prywatne, a lista pozycji niemodyfikowalna.
 */
public class Rental implements Entity<RentalId> {

    public static final int MAX_ITEMS = 3;
    public static final int MAX_INITIAL_DAYS = 14;

    private final RentalId id;
    private final CustomerId customerId;
    private final List<RentalItem> items;
    private RentalPeriod period;
    private RentalStatus status;
    private LocalDate returnDate;

    private Rental(RentalId id, CustomerId customerId, List<RentalItem> items, RentalPeriod period) {
        this.id = Objects.requireNonNull(id, "id");
        this.customerId = Objects.requireNonNull(customerId, "customerId");
        this.items = List.copyOf(items);
        this.period = Objects.requireNonNull(period, "period");
        this.status = RentalStatus.ACTIVE;
    }

    public static Rental open(RentalId id, CustomerId customerId, List<Equipment> equipment, RentalPeriod period) {
        if (equipment.isEmpty() || equipment.size() > MAX_ITEMS) {
            throw new BusinessRuleViolationException(
                    "Wypożyczenie musi obejmować od 1 do " + MAX_ITEMS + " egzemplarzy sprzętu");
        }
        Set<EquipmentId> unique = new HashSet<>();
        for (Equipment e : equipment) {
            if (!unique.add(e.id())) {
                throw new BusinessRuleViolationException("Egzemplarz " + e.id() + " podano więcej niż raz");
            }
        }
        if (period.days() > MAX_INITIAL_DAYS) {
            throw new BusinessRuleViolationException(
                    "Nowe wypożyczenie może trwać najwyżej " + MAX_INITIAL_DAYS + " dni");
        }
        List<RentalItem> items = equipment.stream().map(e -> new RentalItem(e.id(), e.dailyRate())).toList();
        return new Rental(id, customerId, items, period);
    }

    public void markReturned(LocalDate date) {
        requireActive("zwrócić");
        if (date.isBefore(period.start())) {
            throw new BusinessRuleViolationException("Data zwrotu nie może być wcześniejsza niż data wydania");
        }
        returnDate = date;
        status = RentalStatus.RETURNED;
    }

    public void extend(int additionalDays, LocalDate today) {
        throw new UnsupportedOperationException("Przedłużanie nie jest jeszcze zaimplementowane");
    }

    public Money dailyTotal() {
        return items.stream().map(RentalItem::dailyRate).reduce(Money.ZERO, Money::add);
    }

    public boolean isActive() {
        return status == RentalStatus.ACTIVE;
    }

    public boolean isOverdueOn(LocalDate date) {
        return isActive() && period.isOverdueOn(date);
    }

    private void requireActive(String action) {
        if (!isActive()) {
            throw new InvalidStateTransitionException("Nie można " + action + " wypożyczenia " + id + " - jest " + status.label());
        }
    }

    @Override
    public RentalId id() {
        return id;
    }

    public CustomerId customerId() {
        return customerId;
    }

    public List<RentalItem> items() {
        return items;
    }

    public List<EquipmentId> equipmentIds() {
        return items.stream().map(RentalItem::equipmentId).toList();
    }

    public RentalPeriod period() {
        return period;
    }

    public RentalStatus status() {
        return status;
    }

    public Optional<LocalDate> returnDate() {
        return Optional.ofNullable(returnDate);
    }
}
