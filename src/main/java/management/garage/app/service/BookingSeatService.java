package management.garage.app.service;

import lombok.RequiredArgsConstructor;
import management.garage.app.repository.BookingSeatRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class BookingSeatService {
    private final BookingSeatRepository bookingSeatRepository;

    @Transactional
    public void releaseSeats(Integer tripId, List<Integer> seatNumbers) {
        if (tripId == null || seatNumbers == null || seatNumbers.isEmpty()) return;
        bookingSeatRepository.deleteHeldSeats(tripId, seatNumbers);
        // hoặc: bookingSeatRepo.markReleased(tripId, seatNumbers);
    }
}
