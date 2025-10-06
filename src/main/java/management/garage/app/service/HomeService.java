package management.garage.app.service;
import lombok.RequiredArgsConstructor;
import management.garage.app.dto.response.TripCardDTO;
import management.garage.app.entity.BookingStatus;
import management.garage.app.entity.Trip;
import management.garage.app.repository.TripRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class HomeService {
    private final TripRepository tripRepository;
    public List<TripCardDTO> topTripsFrom(String city, int limit) {
        var ok = java.util.EnumSet.of(BookingStatus.PAID, BookingStatus.COMPLETED);
        var rows = tripRepository.topMostBookedByOrigin(
                city,
                ok,
                org.springframework.data.domain.PageRequest.of(0, limit)
        );
        return rows.stream().map(arr -> {
            Trip t = (Trip) arr[0];
            long booked = ((Number) arr[1]).longValue();
            return TripCardDTO.from(t, (int) booked); // xem DTO ở dưới
        }).toList();
    }
}
