package management.garage.app.dto.response;

import java.util.List;

public record StopListDTO(List<StopDTO> pickups, List<StopDTO> dropoffs) { }
