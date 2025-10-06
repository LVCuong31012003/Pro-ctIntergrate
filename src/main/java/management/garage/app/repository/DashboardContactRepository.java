package management.garage.app.repository;

import management.garage.app.entity.ContactMessage;
import management.garage.app.entity.ContactStatus;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DashboardContactRepository extends JpaRepository<ContactMessage, Integer> {
    long countByStatus(ContactStatus status);
    long count(); // tổng phản hồi
}
