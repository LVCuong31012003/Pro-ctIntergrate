package management.garage.app.dto.response;

import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class ReviewVM {
    private String username;
    private Integer rating;
    private String comment;
    private LocalDateTime createdDate;

}
