package management.garage.app.repository;

import management.garage.app.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Integer> {
    Optional<User> findByUsername(String username);
    Optional<User> findByEmailAndIsActive(String username, int isActive);
    boolean existsByUsername(String username);
    boolean existsByEmail(String email);
    @Query("""
    SELECT DISTINCT u FROM User u
    JOIN u.roles r
    WHERE (:q IS NULL OR :q = ''
           OR LOWER(u.fullName) LIKE LOWER(CONCAT('%', :q, '%'))
           OR LOWER(u.phone) LIKE LOWER(CONCAT('%', :q, '%'))
           OR LOWER(u.email) LIKE LOWER(CONCAT('%', :q, '%')))
      AND u.isActive = :isActive
      AND r = management.garage.app.entity.Role.ROLE_CUSTOMER
    """)
    Page<User> search(@Param("q") String q,
                      @Param("isActive") int isActive,
                      Pageable pageable);

}
