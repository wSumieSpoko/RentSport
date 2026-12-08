package pl.wroblewski.rentsport.domain.equipment;

import java.util.EnumMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;
import pl.wroblewski.rentsport.domain.common.Money;

/**
 * Fabryka egzemplarzy sprzętu. Nadaje identyfikator z prefiksem kategorii (np. NAR-3)
 * i przypisuje domyślną stawkę dzienną kategorii, jeśli nie podano własnej.
 */
public class EquipmentFactory {

    private final Map<EquipmentCategory, Money> defaultRates = new EnumMap<>(EquipmentCategory.class);
    private final Map<EquipmentCategory, AtomicInteger> sequences = new EnumMap<>(EquipmentCategory.class);

    public EquipmentFactory() {
        defaultRates.put(EquipmentCategory.SKIS, Money.of(60));
        defaultRates.put(EquipmentCategory.SNOWBOARD, Money.of(70));
        defaultRates.put(EquipmentCategory.BIKE, Money.of(45));
        defaultRates.put(EquipmentCategory.KAYAK, Money.of(80));
        for (EquipmentCategory category : EquipmentCategory.values()) {
            sequences.put(category, new AtomicInteger());
        }
    }

    public Equipment create(EquipmentCategory category, String name) {
        return create(category, name, defaultRateFor(category));
    }

    public Equipment create(EquipmentCategory category, String name, Money dailyRate) {
        int number = sequences.get(category).incrementAndGet();
        return new Equipment(new EquipmentId(category.code() + "-" + number), name, category, dailyRate);
    }

    public Money defaultRateFor(EquipmentCategory category) {
        return defaultRates.get(category);
    }
}
