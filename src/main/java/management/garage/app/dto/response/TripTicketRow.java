package management.garage.app.dto.response;

import java.time.LocalDate;
import java.time.LocalTime;

public record TripTicketRow(
        Integer tripId,
        String code,
        String route,
        LocalDate departDate,
        LocalTime departTime,
        Integer totalSeats,
        Long    bookedSeats,   // đếm từ BookingSeat
        Long    price,         // giá/ghế
        Long    revenue        // SUM(Payment.amount) status=SUCCESS
) {}