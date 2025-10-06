package management.garage.app.dto.response;

import management.garage.app.entity.BookingStatus;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public record BookingAdminRow(
        Integer bookingId,
        Integer busId,
        LocalDateTime createdAt,
        List<Integer> seatNumbers,
        String customerName,
        String route,
        LocalDate departDate,
        BookingStatus status,
        Integer tripId
) {}
