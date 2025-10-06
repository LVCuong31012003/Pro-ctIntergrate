package management.garage.app.dto.response;

import java.time.LocalDateTime;

public record ReviewCard(
        Integer id,
        String username,
        Integer rating,
        LocalDateTime createdDate
) {}
