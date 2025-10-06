package management.garage.app.repository;

import management.garage.app.entity.Bus;
import management.garage.app.entity.BusStatus;
import management.garage.app.entity.BusType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface BusRepository extends JpaRepository<Bus, Integer> {
    Optional<Bus> findByPlateNumber(String plateNumber);
    @Query("""
        SELECT b FROM Bus b
        WHERE (:q IS NULL OR :q = ''
               OR LOWER(b.plateNumber) LIKE LOWER(CONCAT('%', :q, '%')))
          AND b.status = 'ACTIVE'
        """)
    Page<Bus> search(@Param("q") String q,
                     Pageable pageable);
    List<Bus> findAllByStatus(BusStatus status);
}
