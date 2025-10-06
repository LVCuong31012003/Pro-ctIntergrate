package management.garage.app.common;

import management.garage.app.entity.BookingStatus;
import org.springframework.stereotype.Component;

@Component("statusUtils")
public class StatusUtils {
    public String labelStatus(BookingStatus st) {
        if (st == null) return "—";
        return switch (st) {
            case CANCELED -> "Đã Hủy";
            case COMPLETED -> "Đã Đi";
            case PAID -> "Đã Thanh Toán";
            case HOLD -> "Giữ chỗ";
            default -> st.name();
        };
    }
    public String statusClass(BookingStatus st) {
        if (st == null) return "";
        return switch (st) {
            case CANCELED -> "status-canceled";
            case COMPLETED -> "status-done";
            case HOLD, PAID -> "status-booked";
            default -> "";
        };
    }
}