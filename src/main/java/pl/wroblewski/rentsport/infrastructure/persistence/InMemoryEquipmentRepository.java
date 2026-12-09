package pl.wroblewski.rentsport.infrastructure.persistence;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import pl.wroblewski.rentsport.domain.equipment.Equipment;
import pl.wroblewski.rentsport.domain.equipment.EquipmentId;
import pl.wroblewski.rentsport.domain.equipment.EquipmentRepository;
import pl.wroblewski.rentsport.domain.equipment.EquipmentStatus;

public class InMemoryEquipmentRepository implements EquipmentRepository {

    private final Map<EquipmentId, Equipment> store = new LinkedHashMap<>();

    @Override
    public void save(Equipment equipment) {
        store.put(equipment.id(), equipment);
    }

    @Override
    public Optional<Equipment> findById(EquipmentId id) {
        return Optional.ofNullable(store.get(id));
    }

    @Override
    public List<Equipment> findAll() {
        return List.copyOf(store.values());
    }

    @Override
    public List<Equipment> findByStatus(EquipmentStatus status) {
        List<Equipment> result = new ArrayList<>();
        for (Equipment equipment : store.values()) {
            if (equipment.status() == status) {
                result.add(equipment);
            }
        }
        return result;
    }
}
