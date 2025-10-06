package management.garage.app.controller;

import lombok.RequiredArgsConstructor;
import management.garage.app.dto.response.TripTicketsDetailVM;
import management.garage.app.dto.response.TripTicketsPageVM;
import management.garage.app.service.TicketsService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequestMapping("/admin/tickets")
@RequiredArgsConstructor
public class TicketsController {
    private final TicketsService service;
    @GetMapping
    public String list(@RequestParam(required = false) String q,
                       @RequestParam(required = false) Integer tripId,
                       @RequestParam(defaultValue = "0") int page,
                       @RequestParam(defaultValue = "10") int size,
                       @RequestParam(defaultValue = "departDate,DESC") String sort,
                       Model model) {
        TripTicketsPageVM vm = service.listTrips(q, sort, page, size);
        model.addAttribute("vm", vm);
        model.addAttribute("selectedTripId", tripId);

        if (tripId != null) {
            TripTicketsDetailVM detail = service.tripDetail(tripId, null, 0, 10);
            model.addAttribute("detail", detail);
        }
        return "admin/ticket_list";
    }
}
