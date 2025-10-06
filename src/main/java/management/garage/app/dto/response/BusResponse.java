package management.garage.app.dto.response;

import lombok.Data;
import management.garage.app.entity.BusStatus;
import management.garage.app.entity.BusType;

import java.time.LocalDateTime;
import java.util.List;

@Data
public class BusResponse {
    private Integer id;
    private String plateNumber;
    private BusType busType;
    private Integer totalSeats;
    private BusStatus status;
    private String note;
    private List<String> services;
    private LocalDateTime createdAt;
}
