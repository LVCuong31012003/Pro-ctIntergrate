package management.garage.app.dto.response;

import lombok.Data;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@Data
public class TripDetailVM {
    private Integer id;
    private String code;
    private String route;
    private String pickupPoint;     // chuỗi; dưới view sẽ tách ra dòng
    private String dropoffPoint;

    private LocalDate departDate;
    private LocalTime departTime;
    private LocalTime arrivalTime;  // tính sẵn
    private Integer durationMinutes;
    private Long price;

    private String imagePath;       // ảnh duy nhất
    private String busPlate;
    private Integer totalSeats;
    private Long bookedSeats;
    private Long remainingSeats;

    private List<String> amenities; // tên dịch vụ

    // rating
    private double avgRating;
    private long reviewsCount;
}
