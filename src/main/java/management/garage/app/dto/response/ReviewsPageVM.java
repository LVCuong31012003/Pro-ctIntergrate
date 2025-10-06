package management.garage.app.dto.response;

import org.springframework.data.domain.Page;
import java.util.List;

public record ReviewsPageVM(
        Page<ReviewRow> page,      // để dùng phân trang Thymeleaf
        List<ReviewCard> latest5,  // 5 đánh giá gần nhất
        double avgRating,          // trung bình (0..5)
        long totalReviews,         // tổng số đánh giá
        String q,                  // từ khoá
        String sort,               // createdDate,DESC | rating,DESC ...
        String dir                 // asc|desc (chỉ để hiển thị)
) {}