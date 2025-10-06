package management.garage.app.dto.response;

import management.garage.app.entity.BookingStatus;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public record MyTripItem(
        Integer bookingId,
        BookingStatus status,
        Long totalAmount,
        String tripCode,
        Integer tripId,
        String route,
        String pickupPoint, String dropoffPoint,
        LocalDate departDate, LocalTime departTime,
        Integer durationMinutes, Long price,
        String imagePath,
        List<Integer> seatCodes
) {}
