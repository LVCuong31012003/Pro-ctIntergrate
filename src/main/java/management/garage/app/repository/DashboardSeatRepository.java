package management.garage.app.repository;

import management.garage.app.entity.Booking;
import management.garage.app.entity.BookingSeat;
import management.garage.app.entity.BookingStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.Collection;

public interface DashboardSeatRepository extends JpaRepository<BookingSeat, Integer> {
    // Tổng số vé (ghế) đã bán toàn thời gian
    @Query("""
        SELECT COALESCE(COUNT(bs),0)
        FROM BookingSeat bs JOIN bs.booking b
        WHERE b.status IN (:paidStatuses)
    """)
    long countSeatsAll(@Param("paidStatuses") Collection<BookingStatus> paidStatuses);

    // Số ghế bán theo khoảng thời gian
    @Query("""
        SELECT COALESCE(COUNT(bs),0)
        FROM BookingSeat bs JOIN bs.booking b
        WHERE b.createdAt >= :from AND b.createdAt < :to
          AND b.status IN (:paidStatuses)
    """)
    long countSeatsBetween(@Param("from") LocalDateTime from,
                           @Param("to") LocalDateTime to,
                           @Param("paidStatuses") Collection<BookingStatus> paidStatuses);
}
