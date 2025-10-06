package management.garage.app.service;

import lombok.RequiredArgsConstructor;
import management.garage.app.dto.response.StopDTO;
import management.garage.app.dto.response.StopListDTO;
import management.garage.app.entity.TripStop;
import management.garage.app.entity.TripStopType;
import management.garage.app.repository.TripStopRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class TripStopService {
    private final TripStopRepository stopRepo;

    public StopListDTO listForTrip(Integer tripId) {
        List<TripStop> pc = stopRepo.findByTripIdAndTypeOrderByTimeAsc(tripId, TripStopType.PICKUP);
        List<TripStop> dc = stopRepo.findByTripIdAndTypeOrderByTimeAsc(tripId, TripStopType.DROPOFF);

        List<StopDTO> pickups = pc.stream()
                .map(s -> new StopDTO(s.getId(), s.getName(), s.getAddress(),
                        s.getTime() == null ? "" : s.getTime().toString()))
                .toList();

        List<StopDTO> dropoffs = dc.stream()
                .map(s -> new StopDTO(s.getId(), s.getName(), s.getAddress(),
                        s.getTime() == null ? "" : s.getTime().toString()))
                .toList();

        return new StopListDTO(pickups, dropoffs);
    }

}
