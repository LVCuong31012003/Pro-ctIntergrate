package management.garage.app.repository;

import management.garage.app.entity.Review;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ReviewRepository extends JpaRepository<Review, Integer> {
    Page<Review> findByTripIdOrderByCreatedDateDesc(Integer tripId, Pageable pageable);

    @Query("select coalesce(avg(r.rating),0) from Review r where r.trip.id = :tripId")
    double avgRating(@Param("tripId") Integer tripId);

    @Query("select count(r) from Review r where r.trip.id = :tripId")
    long countByTripId(@Param("tripId") Integer tripId);

    boolean existsByTripIdAndUsername(Integer tripId, String username);

    // Các chuyến đã đánh giá của user
    List<Review> findByUsernameOrderByCreatedDateDesc(String username);

//    @EntityGraph(attributePaths = {"trip", "trip.bus"})
//    List<Review> findTop5ByOrderByCreatedDateDesc();
//
//    @Query("SELECT COALESCE(AVG(r.rating),0) FROM Review r")
//    Double avgRating();
//
//    @Query("SELECT COUNT(r) FROM Review r")
//    Long totalReviews();

    @EntityGraph(attributePaths = {"trip", "trip.bus"})
    @Query("""
        SELECT r FROM Review r
        LEFT JOIN r.trip t
        WHERE (:q IS NULL OR :q = '' OR
              LOWER(r.username) LIKE LOWER(CONCAT('%', :q, '%')) OR
              LOWER(COALESCE(r.comment, '')) LIKE LOWER(CONCAT('%', :q, '%')) OR
              LOWER(COALESCE(t.route, '')) LIKE LOWER(CONCAT('%', :q, '%')))
    """)
    Page<Review> search(@Param("q") String q, Pageable pageable);

    @EntityGraph(attributePaths = {"trip", "trip.bus"})
    List<Review> findTop5ByOrderByCreatedDateDesc();

    @Query("SELECT COALESCE(AVG(r.rating),0) FROM Review r")
    Double avgRating();

    @Query("SELECT COUNT(r) FROM Review r")
    Long totalReviews();

}
