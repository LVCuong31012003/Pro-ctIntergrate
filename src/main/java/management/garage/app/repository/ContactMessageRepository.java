package management.garage.app.repository;

import management.garage.app.entity.ContactMessage;
import management.garage.app.entity.ContactStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ContactMessageRepository extends JpaRepository<ContactMessage, Integer> {
    @Query("""
        SELECT c FROM ContactMessage c
        WHERE (:q IS NULL OR :q = '' OR
               LOWER(c.fullName) LIKE LOWER(CONCAT('%', :q, '%')) OR
               LOWER(c.email) LIKE LOWER(CONCAT('%', :q, '%')) OR
               LOWER(COALESCE(c.phone, '')) LIKE LOWER(CONCAT('%', :q, '%')) OR
               LOWER(c.message) LIKE LOWER(CONCAT('%', :q, '%')))
          AND (:status IS NULL OR c.status = :status)
    """)
    Page<ContactMessage> search(@Param("q") String q,
                                @Param("status") ContactStatus status,
                                Pageable pageable);
}
