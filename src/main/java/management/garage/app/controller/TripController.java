package management.garage.app.controller;

import lombok.RequiredArgsConstructor;
import management.garage.app.dto.request.TripRequest;
import management.garage.app.dto.response.BusResponse;
import management.garage.app.dto.response.TripResponse;
import management.garage.app.entity.BusStatus;
import management.garage.app.repository.BusRepository;
import management.garage.app.service.TripService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequiredArgsConstructor
@RequestMapping("/admin/trips")
public class TripController {
   private final TripService tripService;
    private final BusRepository busRepo;
    // LIST

    private void fillMeta(Model model) {
        model.addAttribute("buses", busRepo.findAllByStatus(BusStatus.ACTIVE));
    }

    @GetMapping
    public String list(
            @RequestParam(required = false) String q,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createdAt,DESC") String sort,
            Model model
    ) {
        Sort s = Sort.by(sort.split(",")[0]);
        s = sort.toUpperCase().endsWith(",DESC") ? s.descending() : s.ascending();
        Page<TripResponse> data = tripService.list(q, PageRequest.of(page, size, s));
        model.addAttribute("page", data);
        model.addAttribute("q", q);
        model.addAttribute("sort", sort);
        fillMeta(model);
        return "trip/list";
    }
    @PostMapping
    public String create(@ModelAttribute("form") TripRequest form,
                         @RequestParam(value="image", required=false) MultipartFile image,
                         RedirectAttributes ra) {
        try {
            tripService.create(form, image);
            ra.addFlashAttribute("success","Đã thêm chuyến");
        } catch (RuntimeException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/trips";
    }

    @PostMapping("/{id}")
    public String update(@PathVariable Integer id,
                         TripRequest form,
                         @RequestParam(value="image", required=false) MultipartFile image,
                         RedirectAttributes ra) {
        try {
            tripService.update(id, form, image);
            ra.addFlashAttribute("success","Đã cập nhật chuyến");
        } catch (RuntimeException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/trips";
    }

    @GetMapping(value="/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseBody
    public ResponseEntity<TripResponse> getOne(@PathVariable Integer id) {
        return ResponseEntity.ok(tripService.get(id));
    }
    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Integer id, RedirectAttributes ra) {
        tripService.delete(id);
        ra.addFlashAttribute("success", "Đã xoá chuyến xe");
        return "redirect:/admin/trips";
    }
}
