package management.garage.app.dto.response;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

public record BookingRow(
        Integer bookingId,
        LocalDateTime createdAt,
        String customerName,
        String customerPhone,
        String route,
        LocalDate departDate,
        LocalTime departTime
) {}
