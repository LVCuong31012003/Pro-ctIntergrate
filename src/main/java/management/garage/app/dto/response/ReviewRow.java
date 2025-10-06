package management.garage.app.dto.response;

import java.time.LocalDateTime;

public record ReviewRow(
        Integer id,
        String username,
        Integer busId,
        String tripRoute,
        String commentShort,
        LocalDateTime createdDate,
        Integer rating
) {}
