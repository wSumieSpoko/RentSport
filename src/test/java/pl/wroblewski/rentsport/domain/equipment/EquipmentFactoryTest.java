package pl.wroblewski.rentsport.domain.equipment;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;
import pl.wroblewski.rentsport.domain.common.InvalidValueException;
import pl.wroblewski.rentsport.domain.common.Money;

class EquipmentFactoryTest {

    private final EquipmentFactory factory = new EquipmentFactory();

    @Test
    void createsEquipmentWithCategoryPrefixAndConsecutiveNumbers() {
        Equipment first = factory.create(EquipmentCategory.KAYAK, "Kajak Prijon");
        Equipment second = factory.create(EquipmentCategory.KAYAK, "Kajak Dagger");
        Equipment bike = factory.create(EquipmentCategory.BIKE, "Kross Level");

        assertEquals(new EquipmentId("KAJ-1"), first.id());
        assertEquals(new EquipmentId("KAJ-2"), second.id());
        assertEquals(new EquipmentId("ROW-1"), bike.id());
    }

    @Test
    void appliesDefaultDailyRateOfCategory() {
        Equipment snowboard = factory.create(EquipmentCategory.SNOWBOARD, "Burton Custom");

        assertEquals(Money.of(70), snowboard.dailyRate());
    }

    @Test
    void customRateOverridesDefault() {
        Equipment skis = factory.create(EquipmentCategory.SKIS, "Rossignol Hero", Money.of("85.50"));

        assertEquals(Money.of("85.50"), skis.dailyRate());
    }

    @Test
    void rejectsEquipmentWithoutName() {
        assertThrows(InvalidValueException.class, () -> factory.create(EquipmentCategory.SKIS, "  "));
    }
}
