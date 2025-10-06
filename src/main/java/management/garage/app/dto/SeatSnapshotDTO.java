package management.garage.app.dto;

import java.util.List;

public record SeatSnapshotDTO(Integer totalSeats, List<Integer> unavailable) {
}
