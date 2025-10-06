package management.garage.app.dto.request;

import jakarta.validation.constraints.Min;
import lombok.Data;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;
import java.time.LocalTime;

@Data
public class TripRequest {
    @NotBlank(message = "Mã không được để trống")
    private String code;
    @NotBlank(message = "Tên không được để trống")
    private String driverName;
    private String assistantName;

    @NotNull(message = "Xe không được để trống")
    private Integer busId;

    private String route;
    private String pickupPoint;
    private String dropoffPoint;

    @NotNull(message = "Ngày không được để trống")
    private LocalDate departDate;
    @NotNull(message = "Thời gian không được để trống")
    private LocalTime departTime;

    @NotNull(message = "Thời gian không được để trống")
    @Min(value = 1, message = "Lớn hơn 1")
    private Integer durationMinutes;
    @NotNull(message = "Giá vé không được để trống")
    @Min(value = 0, message = "giá vé lớn hơn 0")
    private Long price;
    private String imageName;
    private String imagePath;

}
