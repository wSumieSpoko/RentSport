package pl.wroblewski.rentsport.application;

import java.util.List;
import java.util.Optional;
import pl.wroblewski.rentsport.domain.common.Money;
import pl.wroblewski.rentsport.domain.equipment.Equipment;
import pl.wroblewski.rentsport.domain.equipment.EquipmentCategory;
import pl.wroblewski.rentsport.domain.equipment.EquipmentFactory;
import pl.wroblewski.rentsport.domain.equipment.EquipmentId;
import pl.wroblewski.rentsport.domain.equipment.EquipmentRepository;
import pl.wroblewski.rentsport.domain.equipment.EquipmentStatus;

/**
 * Przypadki użycia: przyjęcie sprzętu do wypożyczalni i obsługa serwisu.
 */
public class EquipmentService {

    private final EquipmentRepository repository;
    private final EquipmentFactory factory;

    public EquipmentService(EquipmentRepository repository, EquipmentFactory factory) {
        this.repository = repository;
        this.factory = factory;
    }

    public Equipment addEquipment(EquipmentCategory category, String name, Optional<Money> customRate) {
        Equipment equipment = customRate
                .map(rate -> factory.create(category, name, rate))
                .orElseGet(() -> factory.create(category, name));
        repository.save(equipment);
        return equipment;
    }

    public void sendToService(EquipmentId id) {
        Equipment equipment = find(id);
        equipment.sendToService();
        repository.save(equipment);
    }

    public void returnFromService(EquipmentId id) {
        Equipment equipment = find(id);
        equipment.returnFromService();
        repository.save(equipment);
    }

    public List<Equipment> allEquipment() {
        return repository.findAll();
    }

    public List<Equipment> availableEquipment() {
        return repository.findByStatus(EquipmentStatus.AVAILABLE);
    }

    private Equipment find(EquipmentId id) {
        return repository.findById(id).orElseThrow(() -> new NotFoundException("sprzęt", id));
    }
}
