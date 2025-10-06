package management.garage.app.controller;

import lombok.RequiredArgsConstructor;
import management.garage.app.dto.response.BusResponse;
import management.garage.app.dto.response.UserResponse;
import management.garage.app.entity.User;
import management.garage.app.repository.UserRepository;
import management.garage.app.service.UserService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequiredArgsConstructor
@RequestMapping("/admin/users")
public class UserController {
    private final UserService userService;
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
        Page<UserResponse> data = userService.list(q, PageRequest.of(page, size, s));
        model.addAttribute("page", data);
        model.addAttribute("q", q);
        model.addAttribute("sort", sort);

        return "user/list";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Integer id, RedirectAttributes ra) {
        userService.softDelete(id);
        ra.addFlashAttribute("success", "Đã khóa tài khoản");
        return "redirect:/admin/users";
    }


}
