package management.garage.app.repository;

import management.garage.app.entity.Services;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

@Repository
public interface ServicesRepository extends JpaRepository<Services, Integer> {
    List<Services> findByCodeIn(Collection<String> codes);
    Optional<Services> findByCode(String code);
}
