package management.garage.app.repository;

import management.garage.app.entity.BookingSeat;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
@Repository
public interface BookingSeatRepository extends JpaRepository<BookingSeat, Integer> {
    @Modifying
    @Query("""
        DELETE FROM BookingSeat bs
        WHERE bs.trip = :tripId
          AND bs.seatNumber IN :seats
        """)
    void deleteHeldSeats(@Param("tripId") Integer tripId,
                        @Param("seats") List<Integer> seats);
}
