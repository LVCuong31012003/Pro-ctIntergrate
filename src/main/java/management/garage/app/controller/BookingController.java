package management.garage.app.controller;

import lombok.RequiredArgsConstructor;
import management.garage.app.dto.SeatSnapshotDTO;
import management.garage.app.dto.response.StopListDTO;
import management.garage.app.entity.Trip;
import management.garage.app.repository.TripRepository;
import management.garage.app.service.BookingService;
import management.garage.app.service.TripStopService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequiredArgsConstructor
@RequestMapping("/booking")
public class BookingController {
    private final BookingService bookingService;
    private final TripStopService tripStopService;

    // Điểm neo sau login: chỉ redirect về trang chi tiết để mở popup
    @GetMapping("/start")
    public String start(@RequestParam Integer tripId) {
        return "redirect:/trip/" + tripId + "?open=seats";
    }

    // API trả snapshot ghế (JS gọi khi popup mở)
    @GetMapping("/api/seats/{tripId}")
    @ResponseBody
    public SeatSnapshotDTO seats(@PathVariable Integer tripId) {
        return bookingService.snapshot(tripId);
    }


    @GetMapping("/stops/{tripId}")
    @ResponseBody
    public StopListDTO stops(@PathVariable Integer tripId) {
        return tripStopService.listForTrip(tripId);
    }


}
