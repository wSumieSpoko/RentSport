package pl.wroblewski.rentsport.domain.rental;

import java.util.Objects;
import pl.wroblewski.rentsport.domain.common.Money;
import pl.wroblewski.rentsport.domain.equipment.EquipmentId;

/**
 * Pozycja wypożyczenia - egzemplarz sprzętu ze stawką dzienną zapamiętaną w chwili wydania.
 */
public record RentalItem(EquipmentId equipmentId, Money dailyRate) {

    public RentalItem {
        Objects.requireNonNull(equipmentId, "equipmentId");
        Objects.requireNonNull(dailyRate, "dailyRate");
    }
}
