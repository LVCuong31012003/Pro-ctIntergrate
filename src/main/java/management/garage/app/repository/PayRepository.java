package management.garage.app.repository;

import management.garage.app.entity.Payment;
import management.garage.app.entity.PaymentStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PayRepository extends JpaRepository<Payment, Integer> {
    Optional<Payment> findByIdAndStatus(Integer id, PaymentStatus status);
}
