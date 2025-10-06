package management.garage.app.repository;

import management.garage.app.entity.Booking;
import management.garage.app.entity.BookingStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface BookingRepository extends JpaRepository<Booking, Integer> {
    @Query("""
                SELECT COUNT(bs)
                FROM BookingSeat bs
                WHERE bs.trip.id = :tripId
                  AND bs.booking.status IN ('PAID', 'CONFIRMED')
            """)
    long sumBookedSeats(@Param("tripId") Integer tripId);

    @Query("""
                select bs.seatNumber
                from BookingSeat bs
                join bs.booking b
                where bs.trip.id = :tripId
                  and (
                        b.status = :paid
                     or (b.status = :hold and b.expiresAt > :now)
                  )
            """)
    List<Integer> findUnavailableSeats(@Param("tripId") Integer tripId,
                                       @Param("now") LocalDateTime now,
                                       @Param("paid") BookingStatus paid,
                                       @Param("hold") BookingStatus hold);

    @Modifying
    @Query("""
              update Booking b set b.status = management.garage.app.entity.BookingStatus.EXPIRED
              where b.status = management.garage.app.entity.BookingStatus.HOLD and b.expiresAt <= :now
            """)
    int expireHolds(@Param("now") LocalDateTime now);

    @Query("""
              select bs.seatNumber
              from BookingSeat bs
              join bs.booking b
              where b.trip.id = :tripId
                and bs.seatNumber in :seats
                and b.status in :activeStatuses
                and (b.expiresAt is null or b.expiresAt > :now)
            """)
    List<Integer> findConflictedSeats(
            @Param("tripId") Integer tripId,
            @Param("seats") Collection<Integer> seats,
            @Param("activeStatuses") Collection<BookingStatus> activeStatuses,
            @Param("now") LocalDateTime now
    );

    @EntityGraph(attributePaths = {
            "trip", "trip.bus", "pickupStop", "dropoffStop", "seats"
    })
    Optional<Booking> findWithAllById(Integer id);

    Optional<Booking> findById(Integer id);

    @Query("""
              select b from Booking b
              join b.trip t
              where b.userId = :userId
                and b.status in :statuses
                and not exists (
                   select 1 from Review r
                   where r.trip.id = t.id and r.username = :username
                )
              order by b.createdAt desc
            """)
    List<Booking> findPendingReviewBookings(@Param("username") String username,
                                            @Param("userId") Integer userId,
                                            @Param("statuses") Collection<BookingStatus> statuses);

    @Query("""
              SELECT b FROM Booking b
              JOIN FETCH b.trip t
              JOIN FETCH t.bus
              WHERE b.userId = :userId
            """)
    List<Booking> findAllWithTripByUser(@Param("userId") Integer userId);

    //jhuyr vé
    @EntityGraph(attributePaths = {"seats", "trip"})
    Optional<Booking> findByIdAndUserId(Integer id, Integer userId);

    @EntityGraph(attributePaths = {
            "trip", "seats", "pickupStop", "dropoffStop"
    })
    @Query("""
               select b from Booking b
               left join b.trip t
               where
                 (
                      :q is null or :q = '' or
                      cast(b.id as string) like concat('%', :q, '%') or
                      lower(coalesce(b.contactName, '')) like concat('%', lower(:q), '%') or
                      lower(coalesce(b.contactPhone, '')) like concat('%', lower(:q), '%') or
                      lower(coalesce(t.route, '')) like concat('%', lower(:q), '%')
                 )
                 and (:dateFrom is null or b.createdAt >= :dateFrom)
                 and (:dateTo   is null or b.createdAt <  :dateTo)
            """)
    Page<Booking> searchBookings(@Param("q") String q,
                                 @Param("dateFrom") LocalDateTime dateFrom,
                                 @Param("dateTo") LocalDateTime dateTo,
                                 Pageable pageable);


    // chi tiết khách của 1 trip (load seats + stops để hiển thị)
    @EntityGraph(attributePaths = {"seats", "pickupStop", "dropoffStop"})
    @Query("""
                SELECT b FROM Booking b
                WHERE b.trip.id = :tripId
                  AND (
                    :q IS NULL OR :q = '' OR
                    CAST(b.id as string) LIKE CONCAT('%', :q, '%') OR
                    LOWER(COALESCE(b.contactName, ''))  LIKE LOWER(CONCAT('%', :q, '%')) OR
                    LOWER(COALESCE(b.contactPhone, '')) LIKE LOWER(CONCAT('%', :q, '%')) OR
                    LOWER(COALESCE(b.contactEmail, '')) LIKE LOWER(CONCAT('%', :q, '%'))
                  )
            """)
    Page<Booking> findByTrip(@Param("tripId") Integer tripId,
                             @Param("q") String q,
                             Pageable pageable);

    @Query("""
               SELECT b.trip.id, COALESCE(SUM(b.finalAmount), 0)
               FROM Booking b
               WHERE b.status IN (management.garage.app.entity.BookingStatus.PAID,
                                  management.garage.app.entity.BookingStatus.COMPLETED)
                 AND b.trip.id IN :tripIds
               GROUP BY b.trip.id
            """)
    List<Object[]> sumRevenueByTripIds(@Param("tripIds") Collection<Integer> tripIds);

    Optional<Booking> findByProviderOrderId(String providerOrderId);
}
