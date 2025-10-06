package management.garage.app.repository;

import management.garage.app.entity.BookingStatus;
import management.garage.app.entity.Trip;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface TripRepository extends JpaRepository<Trip, Integer> {
    Optional<Trip> findByCodeAndIsActive(String code, int isActive);

    Optional<Trip> findByIdAndIsActive(Integer id, int isActive);
    @EntityGraph(attributePaths = {"bus"})
    @Query("""
        SELECT t FROM Trip t
        WHERE (:q IS NULL OR :q='' OR LOWER(t.code) LIKE LOWER(CONCAT('%',:q,'%'))
               OR LOWER(t.driverName) LIKE LOWER(CONCAT('%',:q,'%')))
          AND t.isActive = :isActive
    """)
    Page<Trip> search(@Param("q") String q,
                      @Param("isActive") int isActive,
                      Pageable pageable);

    // Đếm ghế đã đặt theo danh sách tripId (loại CANCELED)
    @Query("""
        SELECT bs.trip.id, COUNT(bs.id)
        FROM BookingSeat bs
        JOIN bs.booking b
        WHERE b.status IN (management.garage.app.entity.BookingStatus.PAID,
                           management.garage.app.entity.BookingStatus.COMPLETED)
          AND bs.trip.id IN :tripIds
        GROUP BY bs.trip.id
    """)
    List<Object[]> countBookedSeatsByTripIds(@Param("tripIds") Collection<Integer> tripIds);

//    @Query("""
//              SELECT t FROM Trip t
//              WHERE
//                LOWER(TRIM(t.route)) LIKE LOWER(CONCAT(:city, ' - %')) OR
//                LOWER(TRIM(t.route)) LIKE LOWER(CONCAT(:city, '- %'))  OR
//                LOWER(TRIM(t.route)) LIKE LOWER(CONCAT(:city, ' -%'))  OR
//                LOWER(TRIM(t.route)) LIKE LOWER(CONCAT(:city, '-%'))
//              ORDER BY t.price ASC, t.durationMinutes ASC
//            """)
//    Page<Trip> findTopByRouteOrigin(@Param("city") String city, Pageable pageable);

    // TripRepository.java
    @Query("""
  SELECT t,
         SUM(CASE WHEN b.status IN :okStatuses THEN 1 ELSE 0 END) AS bookedCnt
  FROM Trip t
  LEFT JOIN BookingSeat bs ON bs.trip = t
  LEFT JOIN bs.booking b
  WHERE t.isActive = 1
    AND (
      LOWER(TRIM(t.route)) LIKE LOWER(CONCAT(:city, ' - %')) OR
      LOWER(TRIM(t.route)) LIKE LOWER(CONCAT(:city, '- %'))  OR
      LOWER(TRIM(t.route)) LIKE LOWER(CONCAT(:city, ' -%'))  OR
      LOWER(TRIM(t.route)) LIKE LOWER(CONCAT(:city, '-%'))
    )
  GROUP BY t
  ORDER BY bookedCnt DESC, t.price ASC, t.durationMinutes ASC
""")
    List<Object[]> topMostBookedByOrigin(@Param("city") String city,
                                         @Param("okStatuses") java.util.Collection<BookingStatus> okStatuses,
                                         org.springframework.data.domain.Pageable pageable);


    @Query("""
        SELECT t FROM Trip t
        WHERE (:route IS NULL OR :route = '' OR LOWER(t.route) LIKE LOWER(CONCAT('%', :route, '%')))
          AND (:departDate IS NULL OR t.departDate = :departDate)
          AND (:departTime IS NULL OR t.departTime = :departTime)
        """)
    Page<Trip> searchTrips(@Param("route") String route,
                           @Param("departDate") LocalDate departDate,
                           @Param("departTime") LocalTime departTime,
                           Pageable pageable);

    @EntityGraph(attributePaths = {"bus", "bus.services"})
    Optional<Trip> findById(Integer id);


    @EntityGraph(attributePaths = {"bus"})
    @Query("""
        SELECT t FROM Trip t
        WHERE (:q IS NULL OR :q = '' OR
              LOWER(COALESCE(t.code, ''))  LIKE LOWER(CONCAT('%', :q, '%')) OR
              LOWER(COALESCE(t.route, '')) LIKE LOWER(CONCAT('%', :q, '%')))
    """)
    Page<Trip> search(@Param("q") String q, Pageable pageable);


    @Query("""
       SELECT t FROM Trip t
       WHERE t.isActive = 1
         AND (
              (LOWER(t.pickupPoint)  LIKE LOWER(CONCAT('%', :origin, '%'))
               AND LOWER(t.dropoffPoint) LIKE LOWER(CONCAT('%', :dest, '%')))
              OR
              (:roundtrip = true AND
               LOWER(t.pickupPoint)  LIKE LOWER(CONCAT('%', :dest, '%'))
               AND LOWER(t.dropoffPoint) LIKE LOWER(CONCAT('%', :origin, '%')))
         )
         AND (:departDate IS NULL OR t.departDate = :departDate)
         AND (:departTime IS NULL OR t.departTime >= :departTime)
    """)
    Page<Trip> searchByCities(@Param("origin") String origin,
                              @Param("dest") String dest,
                              @Param("roundtrip") boolean roundtrip,
                              @Param("departDate") LocalDate departDate,
                              @Param("departTime") LocalTime departTime,
                              Pageable pageable);

    // fallback khi người dùng chỉ gõ 1 đầu: "Hà Nội"
    @Query("""
       SELECT t FROM Trip t
       WHERE t.isActive = 1
         AND (
             LOWER(t.route) LIKE LOWER(CONCAT('%', :q, '%'))
             OR LOWER(t.pickupPoint)  LIKE LOWER(CONCAT('%', :q, '%'))
             OR LOWER(t.dropoffPoint) LIKE LOWER(CONCAT('%', :q, '%'))
         )
         AND (:departDate IS NULL OR t.departDate = :departDate)
         AND (:departTime IS NULL OR t.departTime >= :departTime)
    """)
    Page<Trip> searchByLooseRoute(@Param("q") String q,
                                  @Param("departDate") LocalDate departDate,
                                  @Param("departTime") LocalTime departTime,
                                  Pageable pageable);

    @Query("""
  SELECT t FROM Trip t
  WHERE (:activeOnly = false OR t.isActive = 1)
    AND (
      REPLACE(LOWER(TRIM(t.route)), ' ', '') =
          LOWER(CONCAT(REPLACE(:origin, ' ', ''), '-', REPLACE(:dest, ' ', '')))
      OR
      (:roundtrip = true AND
       REPLACE(LOWER(TRIM(t.route)), ' ', '') =
          LOWER(CONCAT(REPLACE(:dest, ' ', ''), '-', REPLACE(:origin, ' ', ''))))
    )
    AND (:departDate IS NULL OR t.departDate = :departDate)
    AND (:departTime IS NULL OR t.departTime >= :departTime)
""")
    Page<Trip> searchByRouteExactNormalized(@Param("origin") String origin,
                                            @Param("dest") String dest,
                                            @Param("roundtrip") boolean roundtrip,
                                            @Param("departDate") LocalDate departDate,
                                            @Param("departTime") LocalTime departTime,
                                            @Param("activeOnly") boolean activeOnly,
                                            Pageable pageable);
}
