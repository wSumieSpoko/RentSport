package pl.wroblewski.rentsport.domain.equipment;

import java.util.Objects;
import pl.wroblewski.rentsport.domain.common.Entity;
import pl.wroblewski.rentsport.domain.common.InvalidStateTransitionException;
import pl.wroblewski.rentsport.domain.common.InvalidValueException;
import pl.wroblewski.rentsport.domain.common.Money;

/**
 * Egzemplarz sprzętu. Sam pilnuje dozwolonych przejść między stanami:
 * DOSTĘPNY -> WYPOŻYCZONY -> DOSTĘPNY oraz DOSTĘPNY -> W SERWISIE -> DOSTĘPNY.
 */
public class Equipment implements Entity<EquipmentId> {

    private final EquipmentId id;
    private final String name;
    private final EquipmentCategory category;
    private final Money dailyRate;
    private EquipmentStatus status;

    public Equipment(EquipmentId id, String name, EquipmentCategory category, Money dailyRate) {
        if (name == null || name.isBlank()) {
            throw new InvalidValueException("Nazwa sprzętu nie może być pusta");
        }
        if (dailyRate == null || dailyRate.isZero()) {
            throw new InvalidValueException("Stawka dzienna musi być dodatnia");
        }
        this.id = Objects.requireNonNull(id, "id");
        this.category = Objects.requireNonNull(category, "category");
        this.name = name.strip();
        this.dailyRate = dailyRate;
        this.status = EquipmentStatus.AVAILABLE;
    }

    public void rentOut() {
        changeStatus(EquipmentStatus.AVAILABLE, EquipmentStatus.RENTED, "wypożyczyć");
    }

    public void giveBack() {
        changeStatus(EquipmentStatus.RENTED, EquipmentStatus.AVAILABLE, "przyjąć zwrotu");
    }

    public void sendToService() {
        changeStatus(EquipmentStatus.AVAILABLE, EquipmentStatus.IN_SERVICE, "wysłać do serwisu");
    }

    public void returnFromService() {
        changeStatus(EquipmentStatus.IN_SERVICE, EquipmentStatus.AVAILABLE, "przywrócić z serwisu");
    }

    public boolean isAvailable() {
        return status == EquipmentStatus.AVAILABLE;
    }

    private void changeStatus(EquipmentStatus required, EquipmentStatus target, String action) {
        if (status != required) {
            throw new InvalidStateTransitionException(
                    "Nie można " + action + " sprzętu " + id + " - jego stan to: " + status.label());
        }
        status = target;
    }

    @Override
    public EquipmentId id() {
        return id;
    }

    public String name() {
        return name;
    }

    public EquipmentCategory category() {
        return category;
    }

    public Money dailyRate() {
        return dailyRate;
    }

    public EquipmentStatus status() {
        return status;
    }

    @Override
    public boolean equals(Object o) {
        return o instanceof Equipment other && id.equals(other.id);
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }
}
