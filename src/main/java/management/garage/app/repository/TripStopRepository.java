package management.garage.app.repository;

import management.garage.app.entity.TripStop;
import management.garage.app.entity.TripStopType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TripStopRepository extends JpaRepository<TripStop, Integer> {
    List<TripStop> findByTripIdAndTypeOrderByTimeAsc(Integer tripId, TripStopType type);

}
