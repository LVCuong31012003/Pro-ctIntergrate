package management.garage.app.controller;

import lombok.RequiredArgsConstructor;
import management.garage.app.service.UserService;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequiredArgsConstructor
@RequestMapping("/forgot-password")
public class ForgotPasswordController {
    private final UserService userService;

    @GetMapping("")
    public String showForgotForm() {
        return "auth/forgot-password";
    }

    @PostMapping("/send")
    public String sendOtp(@RequestParam String email, RedirectAttributes ra) {
        boolean ok = userService.sendOtp(email);
        if (ok) {
            ra.addFlashAttribute("success", "Mật khẩu mới đã gửi về email của bạn!");
            return "redirect:/reset-password";
        }
        ra.addFlashAttribute("error", "Email không tồn tại!");
        return "redirect:/login";
    }
}