package management.garage.app.entity;

public enum BookingStatus {
    HOLD,        // giữ chỗ tạm
    PAID,        // đã thanh toán
    CANCELED,    // hủy bởi KH
    EXPIRED,      // quá hạn hold
    COMPLETED        // đã đi xong
}
