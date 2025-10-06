package management.garage.app.dto.response;

import lombok.Data;

import java.time.LocalDate;
import java.time.LocalTime;

@Data
public class TripResponse {
    private Integer id;
    private String code;
    private String driverName;
    private String assistantName;
    private Integer busId;
    private String busPlate;
    private String route;
    private String pickupPoint;
    private String dropoffPoint;
    private LocalDate departDate;
    private LocalTime departTime;
    private Integer durationMinutes;
    private Long price;
    private String imagePath;  // 1 ảnh duy nhất
    private String imageName;
    private int totalSeats;
    private int bookedSeats;
    private LocalTime arrivalTime;
}
