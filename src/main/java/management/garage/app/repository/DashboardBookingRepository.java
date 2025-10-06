package management.garage.app.repository;

import management.garage.app.entity.Booking;
import management.garage.app.entity.BookingStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;

public interface DashboardBookingRepository extends JpaRepository<Booking, Integer> {
    // Vé mới cập nhật
    @EntityGraph(attributePaths = {"trip"})
    @Query("""
        SELECT b FROM Booking b
        WHERE (:q IS NULL OR :q='' OR
               CAST(b.id AS string) LIKE CONCAT('%',:q,'%') OR
               LOWER(COALESCE(b.contactName,''))  LIKE LOWER(CONCAT('%',:q,'%')) OR
               LOWER(COALESCE(b.contactPhone,'')) LIKE LOWER(CONCAT('%',:q,'%')) OR
               LOWER(COALESCE(b.contactEmail,'')) LIKE LOWER(CONCAT('%',:q,'%')) OR
               LOWER(COALESCE(b.trip.route,''))   LIKE LOWER(CONCAT('%',:q,'%')))
    """)
    Page<Booking> searchAll(@Param("q") String q, Pageable pageable);

    // đếm booking theo khoảng thời gian
    @Query("""
        SELECT COUNT(b) FROM Booking b
        WHERE b.createdAt >= :from AND b.createdAt < :to
          AND b.status IN (:paidStatuses)
    """)
    long countBookingsBetween(@Param("from") LocalDateTime from,
                              @Param("to")   LocalDateTime to,
                              @Param("paidStatuses") java.util.Collection<BookingStatus> paidStatuses);

    // Doanh thu (tính theo finalAmount của booking PAID/COMPLETED) theo khoảng
    @Query("""
        SELECT COALESCE(SUM(b.finalAmount),0) FROM Booking b
        WHERE b.createdAt >= :from AND b.createdAt < :to
          AND b.status IN (:paidStatuses)
    """)
    long sumRevenueBetween(@Param("from") LocalDateTime from,
                           @Param("to")   LocalDateTime to,
                           @Param("paidStatuses") java.util.Collection<BookingStatus> paidStatuses);

    // Tổng doanh thu toàn thời gian
    @Query("""
        SELECT COALESCE(SUM(b.finalAmount),0) FROM Booking b
        WHERE b.status IN (:paidStatuses)
    """)
    long sumRevenueAll(@Param("paidStatuses") java.util.Collection<BookingStatus> paidStatuses);
}
