package management.garage.app.dto.response;

import org.springframework.data.domain.Page;

public record TripTicketsDetailVM(
        Integer tripId,
        String route,
        Page<BookingTicketRow> bookings
) {}
