package management.garage.app.controller;

import lombok.RequiredArgsConstructor;
import management.garage.app.entity.ContactMessage;
import management.garage.app.service.ContactService;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/feedbacks")
@RequiredArgsConstructor
public class AdminFeedbackController {
    private final ContactService service;

    @GetMapping
    public String list(@RequestParam(required = false) String q,
                       @RequestParam(required = false) String status,
                       @RequestParam(defaultValue = "0") int page,
                       @RequestParam(defaultValue = "10") int size,
                       @RequestParam(defaultValue = "createdAt,DESC") String sort,
                       Model model) {
        Page<ContactMessage> data = service.list(q, status, page, size, sort);
        model.addAttribute("page", data);
        model.addAttribute("q", q);
        model.addAttribute("status", status);
        model.addAttribute("sort", sort);
        return "admin/feedbacks"; // gắn vào giao diện bạn đưa
    }

    // Xem chi tiết (dùng cho popup 'Xem')
    @GetMapping("/{id}")
    @ResponseBody
    public ContactMessage get(@PathVariable Integer id) {
        return service.get(id);
    }

    @PostMapping("/{id}/reply")
    public String reply(@PathVariable Integer id,
                        @RequestParam String subject,
                        @RequestParam String replyBody,
                        @RequestParam(required = false) String adminNote,
                        RedirectAttributes ra) {
        try {
            service.replyAndEmail(id, subject, replyBody, adminNote);
            ra.addFlashAttribute("success", "Đã thêm xe thành công");
        } catch (IllegalArgumentException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/feedbacks";
    }
}
