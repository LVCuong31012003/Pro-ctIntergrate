package management.garage.app.dto.request;

import lombok.Data;
import org.springframework.web.multipart.MultipartFile;

@Data
public class ReviewCreateRequest {
    private Integer bookingId;      // từ form xác nhận
    private Integer rating;         // 1..5
    private String comment;         // <= 2000 kí tự
    private MultipartFile image;
}
