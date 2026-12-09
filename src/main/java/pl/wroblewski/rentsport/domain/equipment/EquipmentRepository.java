package pl.wroblewski.rentsport.domain.equipment;

import java.util.List;
import java.util.Optional;

/**
 * Kolekcja egzemplarzy sprzętu. Implementacja znajduje się w warstwie infrastruktury.
 */
public interface EquipmentRepository {

    void save(Equipment equipment);

    Optional<Equipment> findById(EquipmentId id);

    List<Equipment> findAll();

    List<Equipment> findByStatus(EquipmentStatus status);
}
