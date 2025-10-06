package management.garage.app.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "booking")
@Data
@NoArgsConstructor
public class Booking {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    private Integer userId;
    @ManyToOne(fetch = FetchType.LAZY)
    private Trip trip;

    @Enumerated(EnumType.STRING)
    private BookingStatus status; // PAID, CONFIRMED, CANCELED...

    private Long totalAmount;
    private LocalDateTime expiresAt;
    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;
    @OneToMany(mappedBy = "booking", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<BookingSeat> seats = new ArrayList<>();

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "pickup_stop_id")
    private TripStop pickupStop;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "dropoff_stop_id")
    private TripStop dropoffStop;

    @Column(length = 100)
    private String contactName;
    @Column(length = 20)
    private String contactPhoneCountry; // "VN +84"
    @Column(length = 30)
    private String contactPhone;
    @Column(length = 150)
    private String contactEmail;

    @Column(nullable = false)
    private Long baseAmount = 0L;   // tổng vé (ko gồm bảo hiểm)
    @Column(nullable = false)
    private Long insuranceFee = 0L; // bảo hiểm
    @Column(nullable = false)
    private Long finalAmount = 0L;  // tổng thanh toán

    @Column(length = 30)
    private String paymentMethod;        // momo/zalopay/...
    private LocalDateTime paidAt;
    private String providerOrderId;
}
