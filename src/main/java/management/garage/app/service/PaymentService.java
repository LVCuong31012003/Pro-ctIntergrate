package management.garage.app.service;

import lombok.RequiredArgsConstructor;
import management.garage.app.entity.Payment;
import management.garage.app.entity.PaymentStatus;
import management.garage.app.repository.PayRepository;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class PaymentService {
    private final PayRepository payRepository;

    public void requestRefund(Integer id, String reason){
        Payment payment = payRepository.findById(id).orElseThrow(() -> new RuntimeException("Payment not found"));
        payment.setStatus(PaymentStatus.CANCELLED);
        payment.setNote(reason);
        payRepository.save(payment);
    }
}
