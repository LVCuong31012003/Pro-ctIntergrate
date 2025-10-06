package management.garage.app.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import jakarta.persistence.*;

import java.time.LocalTime;

@Data
@Entity
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "trip_stop")
@Builder
public class TripStop {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "trip_id", nullable = false)
    private Trip trip;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TripStopType type;         // PICKUP / DROPOFF

    @Column(nullable = false, length = 150)
    private String name;               // "Trạm Hàng Xanh"

    @Column(nullable = false, length = 255)
    private String address;            // "496 Điện Biên Phủ, Bình Thạnh"

    private LocalTime time;
}
