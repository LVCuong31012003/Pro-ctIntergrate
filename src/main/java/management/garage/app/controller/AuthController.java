package management.garage.app.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import management.garage.app.dto.request.RegisterRequest;
import management.garage.app.entity.Role;
import management.garage.app.entity.User;
import management.garage.app.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

import java.util.Set;

@Controller
@RequiredArgsConstructor
public class AuthController {
    private final UserRepository userRepo;
    private final PasswordEncoder encoder;

    @GetMapping("/login")
    public String loginPage() {
        return "auth/login";
    }

    @GetMapping("/register")
    public String registerPage(Model model) {
        model.addAttribute("form", new RegisterRequest());
        return "auth/register";
    }

    @PostMapping("/register")
    public String doRegister(@Valid @ModelAttribute("form") RegisterRequest form,
                             BindingResult bindingResult, Model model) {
        if (userRepo.existsByUsername(form.getUsername())) {
            bindingResult.rejectValue("username", "duplicate", "Tên đăng nhập đã tồn tại");
        }
        if (userRepo.existsByEmail(form.getEmail())) {
            bindingResult.rejectValue("email", "duplicate", "Email đã được sử dụng");
        }
        if (!form.getPassword().equals(form.getConfirmPassword())) {
            bindingResult.rejectValue("confirmPassword", "mismatch", "Mật khẩu nhập lại không khớp");
        }
        if (bindingResult.hasErrors()) {
            return "auth/register";
        }

        User u = new User();
        u.setUsername(form.getUsername());
        u.setEmail(form.getEmail());
        u.setFullName(form.getFullName());
        u.setPhone(form.getPhone());
        u.setPasswordHash(encoder.encode(form.getPassword()));
        u.setRoles(Set.of(Role.ROLE_CUSTOMER)); // mặc định khách hàng

        userRepo.save(u);
        model.addAttribute("message", "Đăng ký thành công. Mời đăng nhập!");
        return "redirect:/login";
    }
}
