package management.garage.app.controller;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import management.garage.app.entity.BookingStatus;
import management.garage.app.repository.BookingRepository;
import management.garage.app.service.VnPayService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.Optional;

@Controller
@RequiredArgsConstructor
public class VnPayController {
    private final VnPayService vnPayService;

    // Bấm “Thanh toán VNPAY”
    @PostMapping("/booking/{id}/pay-vnpay")
    public String payVnpay(@PathVariable Integer id,
                           @RequestParam("contactName") String contactName,
                           @RequestParam("phoneCountry") String phoneCountry,
                           @RequestParam("phone") String phone,
                           @RequestParam("email") String email,
                           @RequestParam(name = "insurance", defaultValue = "false") boolean insurance,
                           HttpServletRequest req) {
        String base = getBaseUrl(req);
        String ip   = Optional.ofNullable(req.getHeader("X-Forwarded-For")).orElse(req.getRemoteAddr());
        String payUrl = vnPayService.createPaymentUrl(id, ip, base,  contactName, phoneCountry, phone, email, insurance, 20_000);
        return "redirect:" + payUrl;
    }

    // Trình duyệt quay về (ReturnUrl) sau khi thanh toán
    @GetMapping("/payment/vnpay/return")
    public String vnpReturn(@RequestParam Map<String,String> params, Model model) {
        boolean ok = vnPayService.verify(params);
        if (ok){
            Integer bookingId = vnPayService.updateBooking(params, true);
            model.addAttribute("success", ok);
            model.addAttribute("params", params);
            return "redirect:/checkout/success?booking=" + bookingId;
        }
        return "payment/vnpay_return";
    }

    private String getBaseUrl(HttpServletRequest req){
        String scheme = Optional.ofNullable(req.getHeader("X-Forwarded-Proto")).orElse(req.getScheme());
        String host = Optional.ofNullable(req.getHeader("X-Forwarded-Host"))
                .orElse(req.getServerName() + ((req.getServerPort()==80||req.getServerPort()==443)?"":":"+req.getServerPort()));
        return scheme + "://" + host;
    }
}
