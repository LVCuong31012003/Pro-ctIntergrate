package management.garage.app.controller;

import lombok.RequiredArgsConstructor;
import management.garage.app.dto.request.ReviewCreateRequest;
import management.garage.app.dto.response.ReviewsPageVM;
import management.garage.app.repository.ReviewRepository;
import management.garage.app.service.ReviewService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequiredArgsConstructor
@RequestMapping("/review")
public class ReviewController {
    private final ReviewService reviewService;

    @PostMapping("")
    public String create(@ModelAttribute ReviewCreateRequest req,
                         @AuthenticationPrincipal UserDetails user,
                         RedirectAttributes ra) {
        try {
            reviewService.createFromBooking(
                    req.getBookingId(),
                    user.getUsername(),
                    req.getRating() != null ? req.getRating() : 5, // nếu form chưa có rating, mặc định 5
                    req.getComment(),
                    req.getImage()
            );
            ra.addFlashAttribute("success", "Đã gửi phản hồi. Cảm ơn bạn!");
        } catch (Exception e) {
            ra.addFlashAttribute("error", "Gửi phản hồi thất bại: " + e.getMessage());
        }
        // quay lại trang xác nhận (đang mở)
        return "redirect:/checkout/success?booking=" + req.getBookingId();
    }

    @GetMapping("")
    public String myReviews(@AuthenticationPrincipal UserDetails user, Model model) {
        String username = user.getUsername();
        model.addAttribute("pending", reviewService.pending(username));   // danh sách Booking chưa review
        model.addAttribute("reviews", reviewService.myReviews(username)); // danh sách Review đã gửi
        return "customer/reviews"; // templates/customer/reviews.html
    }

    @GetMapping("/review-admin")
    public String list(@RequestParam(required = false) String q,
                       @RequestParam(defaultValue = "0") int page,
                       @RequestParam(defaultValue = "10") int size,
                       @RequestParam(defaultValue = "createdDate,DESC") String sort,
                       Model model) {
        ReviewsPageVM vm = reviewService.list(q, sort, page, size);
        model.addAttribute("vm", vm);
        return "admin/review_list"; // template bên dưới
    }
}

