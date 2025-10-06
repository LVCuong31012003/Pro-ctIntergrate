package management.garage.app.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import management.garage.app.entity.ContactMessage;
import management.garage.app.service.ContactService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequiredArgsConstructor
public class ContactController {
    private final ContactService service;
    @GetMapping("/contact")
    public String contactPage(Model model) {
        model.addAttribute("form", new ContactMessage());
        return "customer/contact"; // trang Thymeleaf của bạn
    }

    @PostMapping("/contact")
    public String submitContact(@Valid @ModelAttribute("form") ContactMessage form,
                                BindingResult br,
                                RedirectAttributes ra,
                                Model model) {
        if (br.hasErrors()) {
            model.addAttribute("form", form);
            model.addAttribute("msg", "Vui lòng kiểm tra thông tin.");
            return "customer/contact";
        }
        try {
            service.create(form);
            ra.addFlashAttribute("success", "Gửi thành công");
        } catch (IllegalArgumentException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "customer/contact";
    }
}
