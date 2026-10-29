package cz.cvut.fit.soukatom.repository;

import cz.cvut.fit.soukatom.entity.Rental;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface RentalRepository extends JpaRepository<Rental, Long> {
}
