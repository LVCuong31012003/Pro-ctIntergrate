package management.garage.app.controller;

import lombok.RequiredArgsConstructor;
import management.garage.app.dto.request.UserRequest;
import management.garage.app.entity.User;
import management.garage.app.service.UserService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequiredArgsConstructor
@RequestMapping("/custom-users")
public class UserCustomerController {
    private final UserService userService;

    @GetMapping("")
    public String showProfile(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        if (userDetails == null) {
            return "redirect:/login";
        }
        User user = userService.getByUsername(userDetails.getUsername());
        model.addAttribute("user", user);
        return "customer/profile"; // Thymeleaf view
    }

    // Cập nhật thông tin
    @PostMapping("")
    public String updateProfile(@AuthenticationPrincipal UserDetails userDetails,
                                @ModelAttribute("user") UserRequest form,
                                RedirectAttributes ra) {
        try {
            userService.updateProfile(userDetails.getUsername(), form);
            ra.addFlashAttribute("success", "Cập nhật thông tin thành công!");
        }catch (Exception e) {
            ra.addFlashAttribute("error", "Cập nhật thông tin không thành công!");
        }

        return "redirect:/custom-users";
    }

}
