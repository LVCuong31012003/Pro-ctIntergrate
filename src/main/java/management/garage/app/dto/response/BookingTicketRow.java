package management.garage.app.dto.response;

import management.garage.app.entity.BookingStatus;

import java.time.LocalDateTime;
import java.util.List;

public record BookingTicketRow(
        Integer bookingId,
        String  customerName,
        String  customerEmail,
        String  customerPhone,
        List<Integer> seatNumbers,
        String  pickupPoint,
        String  dropoffPoint,
        BookingStatus status,
        Long    finalAmount,
        LocalDateTime createdAt
) {}