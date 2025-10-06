package management.garage.app.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import management.garage.app.entity.Trip;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class TripCardDTO {
    private Integer tripId;
    private String origin;       // ví dụ: "Hà Nội"
    private String destination;  // dùng dropoffPoint hoặc parse route
    private Integer durationMinutes;
    private Long price;
    private Integer bookedSeats;
    // ----- factories -----
    public static TripCardDTO from(Trip t) {
        return from(t, 0);
    }

    public static TripCardDTO from(Trip t, long bookedSeats) {
        TripCardDTO d = new TripCardDTO();
        d.setTripId(t.getId());
        d.setOrigin(parseOriginFromRoute(t.getRoute()));
        d.setDestination(parseDestinationFromRoute(t.getRoute()));
        d.setDurationMinutes(t.getDurationMinutes());
        d.setPrice(t.getPrice());
        d.setBookedSeats(Math.toIntExact(bookedSeats));
        return d;
    }

    private static boolean isBlank(String s) {
        return s == null || s.trim().isEmpty();
    }


    private static String parseDestinationFromRoute(String route) {
        if (isBlank(route)) return null;
        // split theo dấu '-' với khoảng trắng tùy ý, ví dụ: "Hà Nội - Thái Bình" / "HàNội- TháiBình"
        String[] parts = route.split("\\s*-\\s*");
        if (parts.length >= 2) {
            return parts[parts.length - 1].trim();
        }
        return route.trim(); // không có '-', trả nguyên chuỗi
    }


    private static String parseOriginFromRoute(String route) {
        if (isBlank(route)) return null;
        String[] parts = route.split("\\s*-\\s*");
        if (parts.length >= 1) {
            return parts[0].trim();
        }
        return route.trim();
    }
}
