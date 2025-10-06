package management.garage.app.entity;
import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(
        name = "booking_seats",
        uniqueConstraints = @UniqueConstraint(name="uk_trip_seat", columnNames = {"trip_id","seat_number"})
)
@Data
@NoArgsConstructor
public class BookingSeat {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    // Dưỡng khóa duy nhất theo (trip, seatNumber)
    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "trip_id")
    private Trip trip;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    private Booking booking;

    @Column(name = "seat_number", nullable = false)
    private Integer seatNumber;

    private Long price;// giá tại thời điểm giữ
}
