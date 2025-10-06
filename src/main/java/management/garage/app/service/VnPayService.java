package management.garage.app.service;

import lombok.RequiredArgsConstructor;
import management.garage.app.entity.*;
import management.garage.app.repository.BookingRepository;
import management.garage.app.repository.PayRepository;
import management.garage.app.util.VnPayUtil;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.RoundingMode;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class VnPayService {
    private final VnPayProperties props;
    private final BookingRepository bookingRepo;
    private final PayRepository payRepository;

    // Tạo URL để redirect người dùng sang VNPAY
    @Transactional
    public String createPaymentUrl(Integer bookingId, String clientIp, String baseUrl, String name, String phoneCountry, String phone, String email,
                                   boolean insurance, long insurancePerSeat) {
        Booking b = bookingRepo.findById(bookingId)
                .orElseThrow(() -> new IllegalArgumentException("Booking not found"));

        // TxnRef duy nhất trong ngày
        String txnRef = "ORD" + b.getId() + "_" + System.currentTimeMillis();
        b.setProviderOrderId(txnRef);

        b.setContactName(name);
        b.setContactPhoneCountry(phoneCountry);
        b.setContactPhone(phone);
        b.setContactEmail(email);

        long base = b.getSeats().stream().mapToLong(BookingSeat::getPrice).sum();
        b.setBaseAmount(base);

        long ins = insurance ? insurancePerSeat * b.getSeats().size() : 0L;
        b.setInsuranceFee(ins);
        b.setFinalAmount(base + ins);

        // vẫn giữ trạng thái HOLD/PENDING_PAYMENT đến khi bấm thanh toán
        bookingRepo.save(b);

        // amount * 100 (xu)
//        String amount100 = b.getFinalAmount().setScale(0, RoundingMode.HALF_UP).toPlainString();
        long amountXu = Math.multiplyExact(b.getFinalAmount(), 100L);
        Map<String, String> vnp = new LinkedHashMap<>();
        vnp.put("vnp_Version", "2.1.0");
        vnp.put("vnp_Command", "pay");
        vnp.put("vnp_TmnCode", props.getTmnCode());
        vnp.put("vnp_Amount", String.valueOf(amountXu));
        vnp.put("vnp_CurrCode", "VND");
        vnp.put("vnp_TxnRef", txnRef);
        vnp.put("vnp_OrderInfo", "Thanh toan ve #" + b.getId());
        vnp.put("vnp_OrderType", "other");
        vnp.put("vnp_Locale", "vn");
        vnp.put("vnp_IpAddr", clientIp);
        vnp.put("vnp_ReturnUrl", baseUrl + props.getReturnPath());
        vnp.put("vnp_CreateDate", DateTimeFormatter.ofPattern("yyyyMMddHHmmss").format(LocalDateTime.now()));
        vnp.put("vnp_ExpireDate", DateTimeFormatter.ofPattern("yyyyMMddHHmmss").format(LocalDateTime.now().plusMinutes(15)));

        String secure = VnPayUtil.hashAllFields(vnp, props.getHashSecret());
        vnp.put("vnp_SecureHash", secure);

        // build query
        String query = vnp.entrySet().stream()
                .map(e -> URLEncoder.encode(e.getKey(), StandardCharsets.UTF_8) + "=" +
                        URLEncoder.encode(e.getValue(), StandardCharsets.UTF_8))
                .collect(Collectors.joining("&"));
        return props.getPayUrl() + "?" + query;
    }

    public boolean verify(Map<String, String> params) {
        String received = params.get("vnp_SecureHash");
        String calc = VnPayUtil.hashAllFields(params, props.getHashSecret());
        return calc.equalsIgnoreCase(received);
    }

    public Integer updateBooking(Map<String, String> params, boolean success) {
        Booking booking = bookingRepo.findByProviderOrderId(params.get("vnp_TxnRef"))
                .orElseThrow(() -> new NoSuchElementException("Không tìm thấy booking"));
        Payment p = new Payment();
        if (success) {
            booking.setStatus(BookingStatus.PAID);
            p.setStatus(PaymentStatus.SUCCESS);
        } else {
            booking.setStatus(BookingStatus.CANCELED);
            p.setStatus(PaymentStatus.FAILED);
        }
        bookingRepo.save(booking);
        p.setBooking(booking);
        p.setMethod(PaymentMethod.VNPAY);
        p.setStatus(PaymentStatus.SUCCESS);
        payRepository.save(p);

        return booking.getId();
    }

    // Verify chữ ký từ params trả về (ReturnUrl hoặc IPN)
    public boolean verifySignature(Map<String, String> allParams) {
        Map<String, String> toSign = new HashMap<>(allParams);
        String receivedHash = toSign.remove("vnp_SecureHash");
        String query = VnPayUtil.buildQuery(toSign);
        String calc = VnPayUtil.hmacSHA512(props.getHashSecret(), query);
        return calc.equalsIgnoreCase(receivedHash);
    }

    // Xử lý kết quả (chung cho Return & IPN)
    @Transactional
    public boolean handleResult(Map<String, String> params) {
        if (!verifySignature(params)) return false;

        String txnRef = params.get("vnp_TxnRef");
        String rsp = params.get("vnp_ResponseCode");          // “00” nếu giao dịch thành công
        String transStatus = params.get("vnp_TransactionStatus"); // “00” thành công (IPN)
        Booking b = bookingRepo.findByProviderOrderId(txnRef).orElse(null);
        if (b == null) return false;

        // Ưu tiên TransactionStatus nếu có; nếu không dùng ResponseCode (tùy nguồn)
        boolean success = "00".equals(transStatus) || "00".equals(rsp);

        if (success) b.setStatus(BookingStatus.PAID);
        else if (!BookingStatus.PAID.equals(b.getStatus())) b.setStatus(BookingStatus.CANCELED);

        bookingRepo.save(b);
        return success;
    }
}
