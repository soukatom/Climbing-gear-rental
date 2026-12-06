package cz.cvut.fit.soukatom.repository;

import cz.cvut.fit.soukatom.entity.Rental;
import cz.cvut.fit.soukatom.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface RentalRepository extends JpaRepository<Rental, Long> {
    List<Rental> findByUser(User user);

    boolean existsByEquipmentList_EquipmentId(Long equipmentId);

    @Query("""
        SELECT CASE WHEN COUNT(r) > 0 THEN true ELSE false END
        FROM Rental r
        JOIN r.equipmentList e
        WHERE e.equipmentId = :equipmentId
          AND r.rentalId <> :excludeRentalId
          AND r.returnDateTime IS NULL
          AND r.fromDateTime < :toBuffered
          AND r.toDateTime > :fromBuffered
    """)
    boolean existsConflictingRental(
            @Param("equipmentId") Long equipmentId,
            @Param("excludeRentalId") Long excludeRentalId,
            @Param("fromBuffered") LocalDateTime fromBuffered,
            @Param("toBuffered") LocalDateTime toBuffered
    );
}
