package management.garage.app.controller;

import lombok.RequiredArgsConstructor;
import management.garage.app.dto.response.DashboardVM;
import management.garage.app.service.DashboardService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequiredArgsConstructor
@RequestMapping("/admin")
public class DashboardController {
    private final DashboardService service;

    @GetMapping("/dashboard")
    public String dashboard(@RequestParam(required = false) String q,

                            @RequestParam(defaultValue = "0") int rpage,
                            @RequestParam(defaultValue = "5") int rsize,
                            @RequestParam(defaultValue = "createdAt,DESC") String rsort,

                            @RequestParam(defaultValue = "0") int apage,
                            @RequestParam(defaultValue = "10") int asize,
                            @RequestParam(defaultValue = "createdAt,DESC") String asort,
                            Model model) {
        DashboardVM vm = service.build(q, rpage, rsize, rsort, apage, asize, asort);
        model.addAttribute("vm", vm);
        return "admin/dashboard";
    }
}
