package management.garage.app.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import management.garage.app.dto.request.BusRequest;
import management.garage.app.dto.response.BusResponse;
import management.garage.app.entity.Services;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import management.garage.app.entity.BusStatus;
import management.garage.app.entity.BusType;
import management.garage.app.repository.ServicesRepository;
import management.garage.app.service.BusService;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
@Controller
@RequiredArgsConstructor
@RequestMapping("/admin/buses")
public class BusController {

    private final BusService busService;
    private final ServicesRepository serviceTagRepo;

    // Danh sách cố định để đổ <select>
    private static final BusType[] BUS_TYPES = BusType.values();
    private static final BusStatus[] BUS_STATUSES = BusStatus.values();

    private void fillMeta(Model model) {
        model.addAttribute("busTypes", BUS_TYPES);
        model.addAttribute("statuses", BUS_STATUSES);
        List<Services> services = serviceTagRepo.findAll(Sort.by("code").ascending());
        model.addAttribute("allServices", services);
    }
    // LIST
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
        Page<BusResponse> data = busService.list(q, PageRequest.of(page, size, s));
        model.addAttribute("page", data);
        model.addAttribute("q", q);
        model.addAttribute("sort", sort);
        fillMeta(model);
        return "buses/list"; // templates/buses/list.html
    }

    @PostMapping
    public String create(@Valid @ModelAttribute("form") BusRequest form,
                         BindingResult br,
                         Model model,
                         RedirectAttributes ra) {
        try {
            busService.create(form);
            ra.addFlashAttribute("success", "Đã thêm xe thành công");
        } catch (IllegalArgumentException e) {
            // ví dụ: "Biển số đã tồn tại: 17B-09875"
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/buses";
    }

    // EDIT (submit)
    @PostMapping("/{id}")
    public String update(@PathVariable Integer id,
                         @Valid @ModelAttribute("form") BusRequest form,
                         BindingResult br,
                         Model model,
                         RedirectAttributes ra) {
        if (br.hasErrors()) {
            model.addAttribute("id", id);
            fillMeta(model);
            return "buses/form";
        }
        busService.update(id, form);
        ra.addFlashAttribute("success", "Đã cập nhật xe");
        return "redirect:/admin/buses";
    }

    // DELETE (soft)
    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Integer id, RedirectAttributes ra) {
        busService.softDelete(id);
        ra.addFlashAttribute("success", "Đã xoá (mềm) xe");
        return "redirect:/admin/buses";
    }

    @GetMapping(value="/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseBody
    public ResponseEntity<BusResponse> getOne(@PathVariable Integer id) {
        return ResponseEntity.ok(busService.get(id));
    }
}
