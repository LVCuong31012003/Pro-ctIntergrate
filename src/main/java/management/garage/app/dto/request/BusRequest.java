package management.garage.app.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import management.garage.app.entity.BusStatus;
import management.garage.app.entity.BusType;

import java.util.List;
@Data
public class BusRequest {
    @NotBlank(message = "Biển số xe không được để trống")
    private String plateNumber;
    @NotNull
    private BusType busType;
    @NotNull
    private BusStatus status;
    @NotNull
    @Min(value = 1, message = "Số ghế phải nhiều hơn 1")
    private Integer totalSeats;
    private String note;
    private List<String> serviceCodes;
}
