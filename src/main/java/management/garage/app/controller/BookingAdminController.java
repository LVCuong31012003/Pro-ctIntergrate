package management.garage.app.controller;

import lombok.RequiredArgsConstructor;
import management.garage.app.dto.response.BookingSummaryVM;
import management.garage.app.service.BookingService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequestMapping("/admin/bookings")
@RequiredArgsConstructor
public class BookingAdminController {
    private final BookingService bookingService;
    @GetMapping
    public String list(@RequestParam(required = false) String q,
                       @RequestParam(required = false) Integer page,
                       @RequestParam(required = false) Integer size,
                       @RequestParam(required = false) String sort,   // createdAt/route/...
                       @RequestParam(required = false) String dir,    // asc/desc
                       Model model) {
        var vm = bookingService.list(q, page, size, sort, dir);
        model.addAttribute("vm", vm);
        return "admin/booking_list";
    }

    @GetMapping("/{id}")
    public String detail(@PathVariable Integer id, Model model) {
        BookingSummaryVM vm = bookingService.buildSummary(id);
        model.addAttribute("vm", vm);
        return "admin/booking_detail";
    }
}
