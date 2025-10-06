package management.garage.app.service;

import lombok.RequiredArgsConstructor;
import management.garage.app.dto.response.ReviewCard;
import management.garage.app.dto.response.ReviewRow;
import management.garage.app.dto.response.ReviewsPageVM;
import management.garage.app.entity.*;
import management.garage.app.repository.BookingRepository;
import management.garage.app.repository.ReviewRepository;
import management.garage.app.repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor

public class ReviewService {

    private final BookingRepository bookingRepo;
    private final ReviewRepository reviewRepo;
    private final FileSystemStorageService storage;
    private final UserRepository userRepo;
    private final ReviewRepository reviewRepository;

    public void createFromBooking(Integer bookingId,
                                     String username,
                                     Integer rating,
                                     String comment,
                                     MultipartFile image) {
        // 1) Validate căn bản
        if (rating == null || rating < 1 || rating > 5) {
            throw new IllegalArgumentException("Điểm đánh giá phải từ 1 đến 5");
        }
        if (comment != null && comment.length() > 2000) {
            throw new IllegalArgumentException("Nội dung quá dài (tối đa 2000 ký tự)");
        }

        // 2) Booking phải thuộc về user (tránh người lạ review)
        Booking b = bookingRepo.findById(bookingId)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy booking"));


        Trip trip = b.getTrip();

//        // 3) (Tuỳ chọn) một user chỉ review 1 lần/1 trip
//        if (reviewRepo.existsByTripIdAndUsername(trip.getId(), username)) {
//            throw new IllegalArgumentException("Bạn đã đánh giá chuyến này rồi");
//        }

        // 4) Lưu ảnh nếu có
        String imagePath = null;
        String imageName = null;
        if (image != null && !image.isEmpty()) {
            try {
                imagePath = storage.saveReviewImage(trip.getId(), image);
                imageName = image.getOriginalFilename();
            } catch (IOException e) {
                throw new RuntimeException("Upload ảnh thất bại", e);
            }
        }

        // 5) Lưu Review
        Review r = Review.builder()
                .trip(trip)
                .username(username)
                .rating(rating)
                .comment(comment)
                .imageName(imageName)
                .imagePath(imagePath)
                .build();
        try {
            reviewRepo.save(r);
        }catch (Exception e) {
            throw new RuntimeException("Review thất bại", e);
        }

    }

    public List<Booking> pending(String username) {
        User user = userRepo.findByUsername(username).orElseThrow(
                ()  -> new UsernameNotFoundException("Không tìm thấy user"));
        return bookingRepo.findPendingReviewBookings(
                user.getUsername(),
                user.getId(),
                List.of(BookingStatus.PAID, BookingStatus.HOLD) // trạng thái đủ điều kiện review
        );
    }
    public List<Review> myReviews(String username) {
        return reviewRepo.findByUsernameOrderByCreatedDateDesc(username);
    }

    public ReviewsPageVM list(String q, String sort, int page, int size) {
        // sort key → property JPA
        String sortKey = (sort == null || sort.isBlank()) ? "createdDate,DESC" : sort;
        String[] parts = sortKey.split(",");
        String field = parts[0];
        boolean desc = (parts.length > 1) && "DESC".equalsIgnoreCase(parts[1]);

        Sort s = Sort.by(field);
        s = desc ? s.descending() : s.ascending();
        Pageable pageable = PageRequest.of(Math.max(page,0), Math.max(size,1), s);

        Page<Review> data = reviewRepository.search(q, pageable);

        Page<ReviewRow> mapped = data.map(r -> new ReviewRow(
                r.getId(),
                r.getUsername(),
                r.getTrip() != null && r.getTrip().getBus() != null ? r.getTrip().getBus().getId() : null,
                r.getTrip() != null ? r.getTrip().getRoute() : null,
                shorten(r.getComment(), 80),
                r.getCreatedDate(),
                r.getRating()
        ));

        var latest = reviewRepository.findTop5ByOrderByCreatedDateDesc().stream()
                .map(r -> new ReviewCard(r.getId(), r.getUsername(), r.getRating(), r.getCreatedDate()))
                .toList();

        Double avg = reviewRepository.avgRating(); // có thể null → đã coalesce 0
        Long total = reviewRepository.totalReviews();

        return new ReviewsPageVM(
                mapped,
                latest,
                avg != null ? Math.round(avg * 10.0) / 10.0 : 0.0, // 1 chữ số thập phân
                total != null ? total : 0L,
                q,
                sortKey,
                desc ? "desc" : "asc"
        );
    }

    public Review findOne(Integer id) {
        // nếu bạn muốn popup ajax thì có thể dùng ở API /admin/reviews/{id}
        return reviewRepository.findById(id).orElseThrow();
    }

    private static String shorten(String s, int n) {
        if (s == null) return null;
        s = s.trim();
        return s.length() <= n ? s : s.substring(0, n-1) + "…";
    }
}
