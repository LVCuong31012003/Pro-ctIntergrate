package management.garage.app.controller;

import lombok.RequiredArgsConstructor;
import management.garage.app.dto.response.ReviewVM;
import management.garage.app.dto.response.TripDetailVM;
import management.garage.app.service.TripService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequiredArgsConstructor
public class TripPublicController {
    private final TripService tripService;
    @GetMapping("/trip/{id}")
    public String detail(@PathVariable Integer id,
                         @RequestParam(defaultValue = "0") int page,
                         @RequestParam(defaultValue = "5") int size,
                         Model model) {
        TripDetailVM vm = tripService.getDetail(id);
        Page<ReviewVM> reviews = tripService.getReviews(id, PageRequest.of(page, size));

        model.addAttribute("t", vm);
        model.addAttribute("reviews", reviews);
        return "trip/detail"; // templates/trip/detail.html
    }
}
