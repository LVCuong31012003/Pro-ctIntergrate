package management.garage.app.controller;

import lombok.RequiredArgsConstructor;
import management.garage.app.dto.response.BookingSummaryVM;
import management.garage.app.entity.Booking;
import management.garage.app.service.BookingService;
import management.garage.app.service.TripService;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequiredArgsConstructor
@RequestMapping("/checkout")
public class CheckoutController {
    private final BookingService bookingService;  // bạn đã có

    @PostMapping("/hold")
    public String hold(@RequestParam Integer tripId,
                       @RequestParam String seats,
                       RedirectAttributes ra,
                       Authentication auth) {
        try {
            Integer bookingId = bookingService.holdSeats(tripId, seats, auth.getName());
            return "redirect:/trip/" + tripId + "?open=stops&booking=" + bookingId;
        } catch (IllegalArgumentException ex) {
            ra.addFlashAttribute("error", ex.getMessage());
            return "redirect:/trip/" + tripId + "?open=seats";
        }
    }

    // 5.3 Nhận lựa chọn điểm đón/trả -> cập nhật booking -> chuyển sang trang thanh toán
    @PostMapping("/pickup")
    public String selectPickup(@RequestParam Integer bookingId,
                               @RequestParam Integer pickupStopId,
                               @RequestParam Integer dropoffStopId,
                               RedirectAttributes ra) {
        bookingService.attachStops(bookingId, pickupStopId, dropoffStopId);
        return "redirect:/checkout/pay?booking=" + bookingId;
    }

    // Sau khi chọn pickup/dropoff xong → redirect /checkout/pay?booking=ID
    @GetMapping("/pay")
    public String payPage(@RequestParam("booking") Integer bookingId, Model model) {
        Booking b = bookingService.getForCheckout(bookingId);
        model.addAttribute("b", b);
        return "checkout/pay"; // templates/checkout/pay.html
    }

    @PostMapping("/doPay")
    public String payPage(@RequestParam("bookingId") Integer bookingId,
                          @RequestParam("contactName") String contactName,
                          @RequestParam("phoneCountry") String phoneCountry,
                          @RequestParam("phone") String phone,
                          @RequestParam("email") String email,
                          @RequestParam(name = "insurance", defaultValue = "false") boolean insurance) {

        bookingService.updateContactAndFee(bookingId, contactName, phoneCountry, phone, email, insurance, 20_000);
        return "redirect:/checkout/success?booking=" + bookingId;
    }

    // Lưu thông tin liên hệ + bảo hiểm OK thì vẫn đứng ở trang pay
    @PostMapping("/contact")
    public String updateContact(@RequestParam Integer bookingId,
                                @RequestParam String contactName,
                                @RequestParam String phoneCountry,
                                @RequestParam String phone,
                                @RequestParam String email,
                                @RequestParam(name = "insurance", defaultValue = "false") boolean insurance,
                                RedirectAttributes ra) {
        bookingService.updateContactAndFee(bookingId, contactName, phoneCountry, phone, email, insurance, 20_000);
        ra.addFlashAttribute("success", "Đã lưu thông tin liên hệ");
        return "redirect:/checkout/pay?booking=" + bookingId;
    }
    @GetMapping("/success")
    public String success(@RequestParam("booking") Integer bookingId,
                          @AuthenticationPrincipal UserDetails user,
                          Model model) {
        // Optional: kiểm tra booking đã status PAID/CONFIRMED chưa
        BookingSummaryVM vm = bookingService.buildSummary(bookingId);
        model.addAttribute("vm", vm);
        return "order/success"; // templates/order/success.html
    }
}
