package management.garage.app.controller;

import lombok.RequiredArgsConstructor;
import management.garage.app.dto.response.TripResponse;
import management.garage.app.service.HomeService;
import management.garage.app.service.TripService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Set;

@Controller
@RequiredArgsConstructor
public class HomeController {
    private final HomeService homeService;
    private final TripService tripService;

    @GetMapping("/")
    public String home(Authentication auth, Model model) {
        // Nếu đã đăng nhập -> điều hướng theo role
        if (auth != null
                && auth.isAuthenticated()
                && !(auth instanceof AnonymousAuthenticationToken)) {
            Set<String> roles = AuthorityUtils.authorityListToSet(auth.getAuthorities());
            return roles.contains("ROLE_ADMIN") ? "redirect:/admin" : "redirect:/customer";
        }

        // Chưa đăng nhập -> hiển thị landing + 3 tuyến phổ biến
        model.addAttribute("topHN", homeService.topTripsFrom("Hà Nội", 3));
        model.addAttribute("topHCM", homeService.topTripsFrom("Hồ Chí Minh", 3));
        model.addAttribute("topDN", homeService.topTripsFrom("Đà Nẵng", 3));
        return "home";
    }

    @GetMapping("/admin")
    public String admin() {
        return "admin/dashboard";
    }

    @GetMapping("/customer")
    public String customer(Model model) {
        model.addAttribute("topHN", homeService.topTripsFrom("Hà Nội", 3));
        model.addAttribute("topHCM", homeService.topTripsFrom("Hồ Chí Minh", 3));
        model.addAttribute("topDN", homeService.topTripsFrom("Đà Nẵng", 3));
        return "home";
    }

//    @GetMapping("/")
//    public String home(Model model) {
//        model.addAttribute("topHN", homeService.topTripsFrom("Hà Nội", 3));
//        model.addAttribute("topHCM", homeService.topTripsFrom("Hồ Chí Minh", 3));
//        model.addAttribute("topDN", homeService.topTripsFrom("Đà Nẵng", 3));
//        return "home"; // templates/home/index.html
//    }

    // Form search từ popup (cho phép search không cần login)
    @GetMapping("/search")
    public String search(@RequestParam(required = false) String route,
                         @RequestParam(required = false)
                         @DateTimeFormat(iso = DateTimeFormat.ISO.TIME) LocalTime departTime,
                         @RequestParam(required = false)
                         @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate departDate,
                         @RequestParam(defaultValue = "false") boolean roundtrip,
                         @RequestParam(defaultValue = "0") int page,
                         @RequestParam(defaultValue = "10") int size,
                         @RequestParam(defaultValue = "departDate,ASC,departTime,ASC") String sort,
                         Model model) {

        // build Sort từ chuỗi "field,DIR,field2,DIR2"
        Sort s = Sort.unsorted();
        if (sort != null && !sort.isBlank()) {
            String[] parts = sort.split(",");
            for (int i = 0; i < parts.length; i += 2) {
                String field = parts[i];
                String dir = (i + 1 < parts.length ? parts[i + 1] : "ASC");
                Sort next = Sort.by(field);
                s = s.and("DESC".equalsIgnoreCase(dir) ? next.descending() : next.ascending());
            }
        }
        if (s.isUnsorted()) {
            s = Sort.by("departDate").ascending().and(Sort.by("departTime").ascending());
        }

        // parse route thành origin/destination
        String origin = parseOrigin(route);
        String dest   = parseDestination(route);

        Page<TripResponse> results = tripService.searchRoundtrip(
                origin, dest, departDate, departTime, roundtrip,
                PageRequest.of(page, size, s)
        );

        model.addAttribute("route", route);
        model.addAttribute("departDate", departDate);
        model.addAttribute("departTime", departTime);
        model.addAttribute("roundtrip", roundtrip);
        model.addAttribute("page", results);
        model.addAttribute("sort", sort);

        return "search/results";
    }

    private String parseOrigin(String route) {
        if (route == null) return null;
        String[] parts = route.split("\\s*-\\s*");
        return parts.length >= 1 ? parts[0].trim() : route.trim();
    }

    private String parseDestination(String route) {
        if (route == null) return null;
        String[] parts = route.split("\\s*-\\s*");
        return parts.length >= 2 ? parts[1].trim() : null;
    }
}
