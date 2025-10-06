package management.garage.app.service;

import lombok.RequiredArgsConstructor;
import management.garage.app.dto.response.BookingRow;
import management.garage.app.dto.response.DashboardVM;
import management.garage.app.entity.Booking;
import management.garage.app.entity.BookingStatus;
import management.garage.app.repository.DashboardBookingRepository;
import management.garage.app.repository.DashboardContactRepository;
import management.garage.app.repository.DashboardSeatRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.EnumSet;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class DashboardService {
    private final DashboardBookingRepository bookingRepo;
    private final DashboardSeatRepository seatRepo;
    private final DashboardContactRepository contactRepo;

    private static final Set<BookingStatus> PAID_STATUSES =
            EnumSet.of(BookingStatus.PAID, BookingStatus.COMPLETED);

    public DashboardVM build(String q,
                             int pageRecent, int sizeRecent, String sortRecent,
                             int pageAll, int sizeAll, String sortAll) {

        // --- Khoảng thời gian so sánh 28 ngày ---
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime curFrom = now.minusDays(28);
        LocalDateTime prevFrom = now.minusDays(56);
        LocalDateTime prevTo   = curFrom;

        // --- KPI vé (ghế) ---
        long totalSeats = seatRepo.countSeatsAll(PAID_STATUSES);
        long seatsLast28 = seatRepo.countSeatsBetween(curFrom, now, PAID_STATUSES);
        long seatsPrev28 = seatRepo.countSeatsBetween(prevFrom, prevTo, PAID_STATUSES);
        double seatsGrowth = pctGrowth(seatsPrev28, seatsLast28);

        // --- KPI doanh thu ---
        long revenueAll = bookingRepo.sumRevenueAll(PAID_STATUSES);
        long revLast28  = bookingRepo.sumRevenueBetween(curFrom, now, PAID_STATUSES);
        long revPrev28  = bookingRepo.sumRevenueBetween(prevFrom, prevTo, PAID_STATUSES);
        double revenueGrowth = pctGrowth(revPrev28, revLast28);

        // --- KPI phản hồi ---
        long feedbackTotal = contactRepo.count();

        // --- KPI booking 28 ngày ---
        long bookingsLast28 = bookingRepo.countBookingsBetween(curFrom, now, PAID_STATUSES);

        // --- Bảng "Vé mới cập nhật" ---
        Page<Booking> recentPage = bookingRepo.searchAll(
                q,
                pageRequest(pageRecent, sizeRecent, sortOrDefault(sortRecent, "createdAt,DESC"))
        );
        Page<BookingRow> recentMapped = recentPage.map(this::toRow);

        // --- Bảng "Tổng các vé" (có thể sort khác) ---
        Page<Booking> allPage = bookingRepo.searchAll(
                q,
                pageRequest(pageAll, sizeAll, sortOrDefault(sortAll, "createdAt,DESC"))
        );
        Page<BookingRow> allMapped = allPage.map(this::toRow);

        return new DashboardVM(
                totalSeats, seatsLast28, seatsGrowth,
                feedbackTotal, revenueAll, bookingsLast28, revenueGrowth,
                recentMapped, allMapped,
                q, sortOrDefault(sortRecent, "createdAt,DESC"), sortOrDefault(sortAll, "createdAt,DESC")
        );
    }

    private BookingRow toRow(Booking b) {
        return new BookingRow(
                b.getId(),
                b.getCreatedAt(),
                b.getContactName(),
                b.getContactPhone(),
                b.getTrip()!=null ? b.getTrip().getRoute() : null,
                b.getTrip()!=null ? b.getTrip().getDepartDate() : null,
                b.getTrip()!=null ? b.getTrip().getDepartTime() : null
        );
    }

    private PageRequest pageRequest(int page, int size, String sortKey) {
        String[] parts = sortKey.split(",");
        Sort s = Sort.by(parts[0]);
        if (parts.length>1 && "DESC".equalsIgnoreCase(parts[1])) s = s.descending();
        return PageRequest.of(Math.max(0,page), Math.max(1,size), s);
    }

    private String sortOrDefault(String s, String def) {
        return (s==null || s.isBlank()) ? def : s;
    }

    private double pctGrowth(long prev, long curr) {
        if (prev <= 0) return curr>0 ? 100.0 : 0.0;
        return ((double) (curr - prev) / prev) * 100.0;
    }
}
