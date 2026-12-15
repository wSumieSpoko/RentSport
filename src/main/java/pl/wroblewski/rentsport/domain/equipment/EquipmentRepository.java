package pl.wroblewski.rentsport.domain.equipment;

import java.util.List;
import pl.wroblewski.rentsport.domain.common.Repository;

/**
 * Kolekcja egzemplarzy sprzętu. Implementacja znajduje się w warstwie infrastruktury.
 */
public interface EquipmentRepository extends Repository<Equipment, EquipmentId> {

    List<Equipment> findByStatus(EquipmentStatus status);
}
