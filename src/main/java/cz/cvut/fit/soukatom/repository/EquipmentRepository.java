package cz.cvut.fit.soukatom.repository;

import cz.cvut.fit.soukatom.entity.Equipment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface EquipmentRepository extends JpaRepository<Equipment, Long> {
    Boolean existsByInventoryNumber(Long inventoryNumber);

    @Query("""
        SELECT e FROM Equipment e
        LEFT JOIN e.rentalList prev
            ON prev.returnDateTime IS NULL AND prev.toDateTime <= :fromBuffered
        WHERE e.type = :type
          AND e.brand = :brand
          AND NOT EXISTS (
              SELECT r FROM Rental r
              JOIN r.equipmentList re
              WHERE re = e
                AND r.returnDateTime IS NULL
                AND r.fromDateTime < :toBuffered
                AND r.toDateTime > :fromBuffered
          )
        GROUP BY e
        ORDER BY MAX(prev.toDateTime) ASC NULLS FIRST
    """)
    List<Equipment> findAvailable(
            @Param("type") Equipment.EquipmentType type,
            @Param("brand") Equipment.Brand brand,
            @Param("fromBuffered") LocalDateTime fromBuffered,
            @Param("toBuffered") LocalDateTime toBuffered
    );
}
