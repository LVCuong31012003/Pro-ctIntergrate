package management.garage.app.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "trips")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Trip {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false, unique = true, length = 30)
    private String code;

    @Column(nullable = false, length = 100)
    private String driverName;

    @Column(length = 100)
    private String assistantName;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "bus_id", nullable = false)
    private Bus bus;

    private String route;
    private String pickupPoint;
    private String dropoffPoint;

    @Column(nullable = false)
    private LocalDate departDate;
    @Column(nullable = false)
    private LocalTime departTime;

    @Column(nullable = false)
    private Integer durationMinutes;
    @Column(nullable = false)
    private Long price;

    @Column(length = 255)
    private String imageName;   // tên gốc (để hiển thị)

    @Column(length = 512)
    private String imagePath;

    private int isActive;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", updatable = false)
    private LocalDateTime updatedAt;

    @OneToMany(mappedBy = "trip", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("type ASC, time ASC, id ASC")
    private List<TripStop> stops = new ArrayList<>();
}
