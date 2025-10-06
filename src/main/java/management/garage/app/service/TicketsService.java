package management.garage.app.service;

import lombok.RequiredArgsConstructor;
import management.garage.app.dto.response.BookingTicketRow;
import management.garage.app.dto.response.TripTicketRow;
import management.garage.app.dto.response.TripTicketsDetailVM;
import management.garage.app.dto.response.TripTicketsPageVM;
import management.garage.app.entity.Booking;
import management.garage.app.entity.Trip;
import management.garage.app.repository.BookingRepository;
import management.garage.app.repository.TripRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TicketsService {
    private final TripRepository tripRepo;
    private final BookingRepository bookingRepo;

    public TripTicketsPageVM listTrips(String q, String sort, int page, int size) {
        String sortKey = (sort == null || sort.isBlank()) ? "departDate,DESC" : sort;
        String[] parts = sortKey.split(",");
        String field = parts[0];
        boolean desc = parts.length > 1 && "DESC".equalsIgnoreCase(parts[1]);

        String prop = switch (field) {
            case "departTime" -> "departTime";
            default -> "departDate";
        };
        Sort s = Sort.by(prop);
        s = desc ? s.descending() : s.ascending();

        Pageable pageable = PageRequest.of(Math.max(page, 0), Math.max(size, 1), s);

        Page<Trip> pageTrips = tripRepo.search(q, pageable);

        if (pageTrips.isEmpty()) {
            return new TripTicketsPageVM(Page.empty(pageable), null, q, sortKey, desc ? "desc" : "asc");
        }

        List<Integer> ids = pageTrips.getContent().stream().map(Trip::getId).toList();

        Map<Integer, Long> bookedMap = tripRepo.countBookedSeatsByTripIds(ids)
                .stream()
                .collect(Collectors.toMap(
                        arr -> ((Number) arr[0]).intValue(),
                        arr -> ((Number) arr[1]).longValue()
                ));

        Map<Integer, Long> revenueMap = bookingRepo.sumRevenueByTripIds(ids)
                .stream()
                .collect(Collectors.toMap(
                        arr -> ((Number) arr[0]).intValue(),
                        arr -> ((Number) arr[1]).longValue()
                ));

        Page<TripTicketRow> mapped = pageTrips.map(t -> new TripTicketRow(
                t.getId(),
                t.getCode(),
                t.getRoute(),
                t.getDepartDate(),
                t.getDepartTime(),
                t.getBus() != null ? t.getBus().getTotalSeats() : null,
                bookedMap.getOrDefault(t.getId(), 0L),
                t.getPrice(),
                revenueMap.getOrDefault(t.getId(), 0L)
        ));

        return new TripTicketsPageVM(mapped, null, q, sortKey, desc ? "desc" : "asc");
    }

    // danh sách booking theo 1 trip
    public TripTicketsDetailVM tripDetail(Integer tripId, String q, int page, int size) {
        Pageable pageable = PageRequest.of(Math.max(page, 0), Math.max(size, 1), Sort.by("createdAt").descending());
        Page<Booking> data = bookingRepo.findByTrip(tripId, q, pageable);

        Page<BookingTicketRow> mapped = data.map(b -> new BookingTicketRow(
                b.getId(),
                b.getContactName(),
                b.getContactEmail(),
                b.getContactPhone(),
                b.getSeats() == null ? List.of() :
                        b.getSeats().stream().map(s -> s.getSeatNumber()).sorted().toList(),
                b.getPickupStop() != null ? b.getPickupStop().getName() : null,
                b.getDropoffStop() != null ? b.getDropoffStop().getName() : null,
                b.getStatus(),
                b.getFinalAmount(),
                b.getCreatedAt()
        ));

        String route = data.isEmpty() ? null :
                Optional.ofNullable(data.getContent().get(0).getTrip())
                        .map(Trip::getRoute).orElse(null);

        return new TripTicketsDetailVM(tripId, route, mapped);
    }
}
