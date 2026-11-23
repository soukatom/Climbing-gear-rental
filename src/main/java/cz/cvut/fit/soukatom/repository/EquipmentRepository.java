package cz.cvut.fit.soukatom.repository;

import cz.cvut.fit.soukatom.entity.Equipment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface EquipmentRepository extends JpaRepository<Equipment, Long> {
    Boolean existsByInventoryNumber(Long inventoryNumber);
}
