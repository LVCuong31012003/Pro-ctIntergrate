package management.garage.app.service;

import lombok.RequiredArgsConstructor;
import management.garage.app.dto.SeatSnapshotDTO;
import management.garage.app.dto.response.BookingAdminPageVM;
import management.garage.app.dto.response.BookingAdminRow;
import management.garage.app.dto.response.BookingSummaryVM;
import management.garage.app.entity.*;
import management.garage.app.repository.*;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class BookingService {

    private final TripRepository tripRepo;
    private final BookingRepository bookingRepo;
    private final UserRepository userRepo;
    private final TripStopRepository tripStopRepo;
    private final PayRepository payRepository;
    private static final Duration HOLD_DURATION = Duration.ofMinutes(15);

    public SeatSnapshotDTO snapshot(Integer tripId) {
        Trip t = tripRepo.findById(tripId).orElseThrow();
        List<Integer> unv = bookingRepo.findUnavailableSeats(tripId,
                LocalDateTime.now(),
                BookingStatus.PAID,
                BookingStatus.HOLD);
        int total = (t.getBus()!=null ? t.getBus().getTotalSeats() : 0);
        return new SeatSnapshotDTO(total, unv);
    }

    @Transactional
    public Integer holdSeats(Integer tripId, String seatsCsv, String username) {
        if (tripId == null) throw new IllegalArgumentException("Thiếu tripId");
        List<Integer> requestedSeats = parseSeats(seatsCsv);
        if (requestedSeats.isEmpty()) {
            throw new IllegalArgumentException("Bạn chưa chọn ghế nào");
        }

        // 1) Tìm trip
        Trip trip = tripRepo.findById(tripId)
                .orElseThrow(() -> new NoSuchElementException("Không tìm thấy chuyến"));

        // 2) Validate seat range theo bus
        Integer totalSeats = trip.getBus() != null ? trip.getBus().getTotalSeats() : null;
        if (totalSeats == null) throw new IllegalStateException("Chưa cấu hình tổng số ghế của xe");
        for (Integer s : requestedSeats) {
            if (s == null || s < 1 || s > totalSeats) {
                throw new IllegalArgumentException("Số ghế không hợp lệ: " + s);
            }
        }

        // 3) Kiểm tra ghế đã bị khóa/bán
        LocalDateTime now = LocalDateTime.now();
        List<BookingStatus> locked = List.of(
                BookingStatus.HOLD,  BookingStatus.PAID
        );
        List<Integer> conflicted = bookingRepo.findConflictedSeats(tripId, requestedSeats, locked, now);
        if (!conflicted.isEmpty()) {
            throw new IllegalArgumentException("Một số ghế đã được giữ/bán: " + conflicted);
        }

        // 4) Lấy userId
        Integer userId = userRepo.findByUsername(username)
                .map(User::getId)
                .orElseThrow(() -> new IllegalStateException("Không tìm thấy user: " + username));

        // 5) Tính tiền (đơn giản: price mỗi ghế = trip.price)
        long unitPrice = trip.getPrice() != null ? trip.getPrice() : 0L;
        long totalAmount = unitPrice * requestedSeats.size();

        // 6) Tạo booking HOLD + set expiresAt
        Booking booking = new Booking();
        booking.setUserId(userId);
        booking.setTrip(trip);
        booking.setStatus(BookingStatus.HOLD);
        booking.setTotalAmount(totalAmount);
        booking.setExpiresAt(now.plus(HOLD_DURATION));

        // 7) Thêm BookingSeat
        List<BookingSeat> seatLines = new ArrayList<>();
        for (Integer sn : requestedSeats) {
            BookingSeat line = new BookingSeat();
            line.setBooking(booking);
            line.setSeatNumber(sn);
            line.setPrice(unitPrice);
            line.setTrip(trip);
            seatLines.add(line);
        }
        booking.setSeats(seatLines);

        // 8) Lưu
        Booking saved = bookingRepo.save(booking);
        return saved.getId();
    }

    @Transactional
    public void attachStops(Integer bookingId, Integer pickupId, Integer dropoffId) {
        Booking b = bookingRepo.findById(bookingId).orElseThrow();
        TripStop p = tripStopRepo.findById(pickupId).orElseThrow();
        TripStop d = tripStopRepo.findById(dropoffId).orElseThrow();

        if (!p.getTrip().getId().equals(b.getTrip().getId()) ||
                !d.getTrip().getId().equals(b.getTrip().getId())) {
            throw new IllegalArgumentException("Điểm đón/trả không thuộc chuyến đã đặt");
        }
        if (p.getType() != TripStopType.PICKUP || d.getType() != TripStopType.DROPOFF) {
            throw new IllegalArgumentException("Sai loại điểm đón/trả");
        }
        b.setPickupStop(p);
        b.setDropoffStop(d);
        bookingRepo.save(b);
    }
    @Transactional
    public void updateContactAndFee(Integer bookingId,
                                    String name, String phoneCountry, String phone, String email,
                                    boolean insurance, long insurancePerSeat) {

        Booking b = bookingRepo.findWithAllById(bookingId)
                .orElseThrow(() -> new NoSuchElementException("Không tìm thấy booking"));

        b.setContactName(name);
        b.setContactPhoneCountry(phoneCountry);
        b.setContactPhone(phone);
        b.setContactEmail(email);

        long base = b.getSeats().stream().mapToLong(BookingSeat::getPrice).sum();
        b.setBaseAmount(base);

        long ins = insurance ? insurancePerSeat * b.getSeats().size() : 0L;
        b.setInsuranceFee(ins);
        b.setFinalAmount(base + ins);

        // vẫn giữ trạng thái HOLD/PENDING_PAYMENT đến khi bấm thanh toán
        bookingRepo.save(b);

        Payment p = new Payment();
        p.setBooking(b);

        p.setMethod(PaymentMethod.MOMO);                 // "BANK_TRANSFER"
        p.setStatus(PaymentStatus.SUCCESS);
        payRepository.save(p);

        b.setStatus(BookingStatus.PAID);
        bookingRepo.save(b);

    }
    // Lấy dữ liệu render trang thanh toán
    @Transactional(readOnly = true)
    public Booking getForCheckout(Integer bookingId) {
        Booking b = bookingRepo.findWithAllById(bookingId)
                .orElseThrow(() -> new NoSuchElementException("Không tìm thấy booking"));
        if (b.getStatus() == BookingStatus.CANCELED) {
            throw new IllegalStateException("Booking đã hủy");
        }

        // Base amount = sum seat price (hoặc lấy từ b.totalAmount bạn đã set)
        long base = b.getSeats().stream().mapToLong(BookingSeat::getPrice).sum();
        b.setBaseAmount(base);
        if (b.getInsuranceFee() == null) b.setInsuranceFee(0L);
        b.setFinalAmount(base + b.getInsuranceFee());
        return b;
    }

    public BookingSummaryVM buildSummary(Integer bookingId) {

        Booking b = bookingRepo.findById(bookingId)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy booking"));

        Trip t = b.getTrip();

        // lấy pick/drop nếu có lưu
        String pickupName = null, pickupAddress = null, dropName = null, dropAddress = null;
        LocalTime pickupTime = null;
        LocalTime dropTime = null;
        if (b.getPickupStop() != null) {
            pickupName = b.getPickupStop().getName();
            pickupAddress = b.getPickupStop().getAddress();
            pickupTime = b.getPickupStop().getTime();
        }
        if (b.getDropoffStop() != null) {
            dropName = b.getDropoffStop().getName();
            dropAddress = b.getDropoffStop().getAddress();
            dropTime = b.getDropoffStop().getTime();
        }
        //tính ngày đến nơi

        return BookingSummaryVM.builder()
                .customerName(b.getContactName() )
                .customerEmail(b.getContactEmail() )
                .customerPhone(b.getContactPhone() )

                .bookingId(b.getId())
//                .bookingCode(b.getCode()) // nếu có cột code, còn không bỏ
                .totalAmount(b.getTotalAmount())
                .insurance(b.getInsuranceFee())

                .tripId(t.getId())
                .route(t.getRoute())
                .busName(t.getBus().getPlateNumber()) // hoặc tên nhà xe/model tùy bạn
                .departDate(t.getDepartDate())
                .departTime(t.getDepartTime())
                .durationMinutes(t.getDurationMinutes())
                .finalDate(calculateArrivalDate(t.getDepartDate(), t.getDepartTime(), t.getDurationMinutes()))
                .pickupName(pickupName)
                .pickupAddress(pickupAddress)
                .dropoffName(dropName)
                .dropoffAddress(dropAddress)
                .pickupTime(pickupTime)
                .dropOffTime(dropTime)

                .seatCodes(b.getSeats().stream().map(BookingSeat::getSeatNumber).collect(Collectors.toList()))
                .unitPrice(t.getPrice())
                .imagePath(t.getImagePath())
                .build();
    }
    public BookingAdminPageVM list(String q, Integer page, Integer size, String sort, String dir) {
        int p = page == null || page < 0 ? 0 : page;
        int s = size == null || size <= 0 ? 10 : size;
        String sortField = (sort == null || sort.isBlank()) ? "createdAt" : sort;
        Sort.Direction direction = "asc".equalsIgnoreCase(dir) ? Sort.Direction.ASC : Sort.Direction.DESC;

        Pageable pageable = PageRequest.of(p, s, Sort.by(direction, sortField));

//        BookingStatus st = null;
//        if (status != null && !status.isBlank()) {
//            try { st = BookingStatus.valueOf(status); } catch (IllegalArgumentException ignored) {}
//        }

        // ở đây không dùng lọc ngày, nhưng để tham số cho sẵn
        LocalDateTime dateFrom = null;
        LocalDateTime dateTo = null;

        var pageEntity = bookingRepo.searchBookings(q, dateFrom, dateTo, pageable);

        Page<BookingAdminRow> mapped = pageEntity.map(b -> {
            var trip = b.getTrip();
            Integer busId = trip != null && trip.getBus() != null ? trip.getBus().getId() : null;
            return new BookingAdminRow(
                    b.getId(),
                    busId,
                    b.getCreatedAt(),
                    b.getSeats().stream().map(s1 -> s1.getSeatNumber()).collect(Collectors.toList()),
                    b.getContactName(), // nếu có bảng User thì thay bằng user.fullName
                    trip != null ? trip.getRoute() : null,
                    trip != null ? trip.getDepartDate() : null,
                    b.getStatus(),
                    trip != null ? trip.getId() : null
            );
        });

        return BookingAdminPageVM.from(mapped, q, sortField, direction.name().toLowerCase());
    }

    public Booking findOne(Integer id) {
        return bookingRepo.findById(id).orElseThrow();
    }


    private List<Integer> parseSeats(String csv) {
        if (csv == null || csv.isBlank()) return List.of();
        // ví dụ FE gửi "1, 2,3" hoặc "1|2|3" -> ta normalize theo dấu ","
        String normalized = csv.replaceAll("[|;\\s]+", ",");
        return Arrays.stream(normalized.split(","))
                .map(String::trim)
                .filter(s -> !s.isBlank())
                .map(Integer::valueOf)
                .distinct()
                .sorted()
                .toList();
    }
    private LocalDateTime calculateArrivalDateTime(LocalDate departDate, LocalTime departTime, Integer durationMinutes) {
        if (departDate == null || departTime == null || durationMinutes == null) {
            return null;
        }

        LocalDateTime departDateTime = LocalDateTime.of(departDate, departTime);
        return departDateTime.plusMinutes(durationMinutes);
    }
//   Lấy ngày đến nơi (LocalDate)
    private LocalDate calculateArrivalDate(LocalDate departDate, LocalTime departTime, Integer durationMinutes) {
        LocalDateTime arrivalDateTime = calculateArrivalDateTime(departDate, departTime, durationMinutes);
        return arrivalDateTime != null ? arrivalDateTime.toLocalDate() : null;
    }


}
