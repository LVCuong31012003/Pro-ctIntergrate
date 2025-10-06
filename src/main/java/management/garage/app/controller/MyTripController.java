package management.garage.app.controller;

import lombok.RequiredArgsConstructor;
import management.garage.app.service.TripService;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequiredArgsConstructor
@RequestMapping("/customer/my-trips")
public class MyTripController {
    private final TripService myTripService;

    @GetMapping
    public String list(@AuthenticationPrincipal UserDetails user, Model model) {
        // tự lấy từ account
        var vm = myTripService.listForUser(user.getUsername());
        model.addAttribute("vm", vm);
        return "customer/my_trips"; // templates/customer/my_trips.html
    }

    @PostMapping("/{bookingId}/cancel")
    public String cancel(@PathVariable Integer bookingId,
                         @RequestParam(required = false) String reason,
                         @AuthenticationPrincipal UserDetails user,
                         RedirectAttributes ra) {
        myTripService.cancel(bookingId, user.getUsername(), reason);
        ra.addFlashAttribute("success", "Đã hủy vé");
        return "redirect:/customer/my-trips";
    }
}
