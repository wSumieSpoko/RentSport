package pl.wroblewski.rentsport.infrastructure.persistence;

import java.util.List;
import pl.wroblewski.rentsport.domain.equipment.Equipment;
import pl.wroblewski.rentsport.domain.equipment.EquipmentId;
import pl.wroblewski.rentsport.domain.equipment.EquipmentRepository;
import pl.wroblewski.rentsport.domain.equipment.EquipmentStatus;

public class InMemoryEquipmentRepository extends InMemoryRepository<Equipment, EquipmentId>
        implements EquipmentRepository {

    @Override
    public List<Equipment> findByStatus(EquipmentStatus status) {
        return findAllMatching(equipment -> equipment.status() == status);
    }
}
