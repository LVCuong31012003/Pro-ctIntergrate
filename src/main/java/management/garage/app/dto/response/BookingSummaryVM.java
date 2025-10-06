package management.garage.app.dto.response;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@Data
@Builder
public class BookingSummaryVM {
    // Customer
    private String customerName;
    private String customerEmail;
    private String customerPhone;

    // Booking
    private Integer bookingId;
    private String bookingCode;   // nếu bạn tạo mã vé riêng
    private Long totalAmount;
    private Long insurance;    // nếu có tick bảo hiểm

    // Trip
    private Integer tripId;
    private String route;
    private String busName;       // ví dụ tên nhà xe hoặc model
    private LocalDate departDate;
    private LocalTime departTime;
    private Integer durationMinutes;
    private LocalDate finalDate;

    // Stops
    private String pickupName;
    private String pickupAddress;
    private String dropoffName;
    private String dropoffAddress;
    private LocalTime pickupTime;
    private LocalTime dropOffTime;
    // Seats
    private List<Integer> seatCodes;   // vd: ["3T","4T"]
    private Long unitPrice;           // giá/ghế

    // Image
    private String imagePath;
}
