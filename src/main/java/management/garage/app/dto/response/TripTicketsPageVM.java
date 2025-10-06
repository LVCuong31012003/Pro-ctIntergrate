package management.garage.app.dto.response;

import org.springframework.data.domain.Page;

public record TripTicketsPageVM(
        Page<TripTicketRow> trips,
        Integer selectedTripId, // null nếu chưa chọn
        String q,
        String sort, // departDate,ASC/DESC
        String dir
) {}

