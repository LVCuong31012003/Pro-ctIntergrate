package management.garage.app.service;

import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import management.garage.app.dto.request.TripRequest;
import management.garage.app.dto.response.*;
import management.garage.app.entity.*;
import management.garage.app.repository.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TripService {
    private final TripRepository tripRepository;
    private final ReviewRepository reviewRepo;
    private final BookingRepository bookingRepo;
    private final BookingSeatService bookingSeatService;
    private final BusRepository busRepo;
    private final StorageService storage;
    private final PaymentService paymentService;
    private final UserRepository userRepository;

    public Page<TripResponse> list(String q, Pageable pageable) {
        Page<Trip> page = tripRepository.search(q, 1, pageable); // 1 = active
        if (page.isEmpty()) return Page.empty(pageable);

        // Lấy các tripId trong trang hiện tại
        List<Integer> ids = page.getContent().stream()
                .map(Trip::getId)
                .toList();

        // Đếm số ghế đã đặt cho toàn bộ ids chỉ với 1 query
        Map<Integer, Long> bookedMap = tripRepository.countBookedSeatsByTripIds(ids)
                .stream()
                .collect(Collectors.toMap(
                        arr -> (Integer) arr[0],
                        arr -> (Long) arr[1]
                ));

        // Map sang TripResponse, gán bookedSeats
        List<TripResponse> dtos = page.getContent().stream()
                .map(t -> {
                    TripResponse r = toResponse(t);
                    long booked = bookedMap.getOrDefault(t.getId(), 0L);
                    r.setBookedSeats(Math.toIntExact(booked)); // hoặc (int) booked nếu chắc chắn nhỏ
                    return r;
                })
                .toList();

        return new PageImpl<>(dtos, pageable, page.getTotalElements());
    }

    public TripResponse get(Integer id) {
        return toResponse(tripRepository.findByIdAndIsActive(id, 1)
                .orElseThrow(() -> new EntityNotFoundException("Không tìm thấy chuyến id=" + id)));
    }

    @Transactional
    public TripResponse create(TripRequest dto, MultipartFile image) {
        tripRepository.findByCodeAndIsActive(dto.getCode(), 1).ifPresent(t -> {
            throw new IllegalArgumentException("Mã chuyến đã tồn tại: " + dto.getCode());
        });
        Bus bus = busRepo.findById(dto.getBusId())
                .orElseThrow(() -> new IllegalArgumentException("Xe không tồn tại: id=" + dto.getBusId()));

        Trip t = Trip.builder()
                .code(dto.getCode().trim())
                .driverName(dto.getDriverName().trim())
                .assistantName(dto.getAssistantName())
                .bus(bus)
                .route(dto.getRoute())
                .pickupPoint(dto.getPickupPoint())
                .dropoffPoint(dto.getDropoffPoint())
                .departDate(dto.getDepartDate())
                .departTime(dto.getDepartTime())
                .durationMinutes(dto.getDurationMinutes())
                .price(dto.getPrice())
                .isActive(1)
                .build();

        Trip saved = tripRepository.save(t);

        // Lưu ảnh (nếu có)
        if (image != null && !image.isEmpty()) {
            try {
                String sub = "trips/" + saved.getId(); // trùng với WebMvc static mapping
                String path = storage.saveOne(image, sub);
                saved.setImageName(image.getOriginalFilename());
                saved.setImagePath(path); // vd: uploads/trips/{id}/{uuid}.jpg
            } catch (IOException e) {
                throw new RuntimeException("Lưu ảnh thất bại: " + e.getMessage(), e);
            }
        }


        return toResponse(saved);
    }

    @Transactional
    public TripResponse update(Integer id, TripRequest dto, MultipartFile newImage) {
        Trip t = tripRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Không tìm thấy chuyến id=" + id));

        if (!t.getCode().equals(dto.getCode())) {
            tripRepository.findByCodeAndIsActive(dto.getCode(), 1).ifPresent(x -> {
                throw new IllegalArgumentException("Mã chuyến đã tồn tại: " + dto.getCode());
            });
        }
        Bus bus = busRepo.findById(dto.getBusId())
                .orElseThrow(() -> new IllegalArgumentException("Xe không tồn tại: id=" + dto.getBusId()));

        t.setCode(dto.getCode().trim());
        t.setDriverName(dto.getDriverName().trim());
        t.setAssistantName(dto.getAssistantName());
        t.setBus(bus);
        t.setRoute(dto.getRoute());
        t.setPickupPoint(dto.getPickupPoint());
        t.setDropoffPoint(dto.getDropoffPoint());
        t.setDepartDate(dto.getDepartDate());
        t.setDepartTime(dto.getDepartTime());
        t.setDurationMinutes(dto.getDurationMinutes());
        t.setPrice(dto.getPrice());

        // xử lý ảnh ghi đè nếu upload mới
        if (newImage != null && !newImage.isEmpty()) {
            try {
                // xoá thư mục ảnh cũ để tránh rác
                storage.deleteRecursive("uploads/trips/" + id);
                String path = storage.saveOne(newImage, "trips/" + id);
                t.setImageName(newImage.getOriginalFilename());
                t.setImagePath(path);
            } catch (IOException e) {
                throw new RuntimeException("Lưu ảnh thất bại: " + e.getMessage(), e);
            }
        }

        return toResponse(t);
    }

    @Transactional
    public void delete(Integer id) {
        var trip = tripRepository.findByIdAndIsActive(id, 1)
                .orElseThrow(() -> new EntityNotFoundException("Không tìm thấy trip id=" + id));
        trip.setIsActive(0);
        try {
            storage.deleteRecursive("uploads/trips/" + id);
        } catch (IOException ignored) {
        }
    }

    //    public Page<TripResponse> search(String route,
//                                     LocalDate departDate,
//                                     LocalTime departTime,
//                                     Pageable pageable) {
//
//        String r = (route == null) ? null : route.trim();
//        Page<Trip> page = tripRepository.searchTrips(r, departDate, departTime, pageable);
//
//        return page.map(t -> {
//            TripResponse res = toResponse(t);
//            // tính giờ đến an toàn
//            if (t.getDepartTime() != null && t.getDurationMinutes() != null) {
//                res.setArrivalTime(t.getDepartTime().plusMinutes(t.getDurationMinutes().longValue()));
//            } else {
//                res.setArrivalTime(null);
//            }
//            return res;
//        });
//    }
    public Page<TripResponse> searchRoundtrip(String origin,
                                              String dest,
                                              LocalDate departDate,
                                              LocalTime departTime,
                                              boolean roundtrip,
                                              Pageable pageable) {
        boolean hasBoth = notBlank(origin) && notBlank(dest);

        if (hasBoth) {
            // BẬT activeOnly tuỳ ý (true nếu chỉ muốn hiện trip đang mở)
            return tripRepository
                    .searchByRouteExactNormalized(origin, dest, roundtrip, departDate, departTime, true, pageable)
                    .map(this::toResponse);
        } else {
            // Fallback: tìm lỏng theo route/pickup/dropoff nếu người dùng chỉ nhập 1 đầu
            return tripRepository
                    .searchByLooseRoute(notBlank(origin) ? origin : dest, departDate, departTime, pageable)
                    .map(this::toResponse);
        }
    }
    private boolean notBlank(String s){ return s != null && !s.trim().isEmpty(); }
    public TripDetailVM getDetail(Integer id) {
        Trip t = tripRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("Trip not found"));
        TripDetailVM vm = new TripDetailVM();
        vm.setId(t.getId());
        vm.setCode(t.getCode());
        vm.setRoute(t.getRoute());
        vm.setPickupPoint(t.getPickupPoint());
        vm.setDropoffPoint(t.getDropoffPoint());
        vm.setDepartDate(t.getDepartDate());
        vm.setDepartTime(t.getDepartTime());
        vm.setDurationMinutes(t.getDurationMinutes());
        vm.setPrice(t.getPrice());
        vm.setImagePath(t.getImagePath());

        // arrivalTime
        if (t.getDepartTime() != null && t.getDurationMinutes() != null) {
            vm.setArrivalTime(t.getDepartTime().plusMinutes(t.getDurationMinutes().longValue()));
        }

        // bus info
        if (t.getBus() != null) {
            vm.setBusPlate(t.getBus().getPlateNumber());
            vm.setTotalSeats(t.getBus().getTotalSeats());
            // amenities
            List<String> am = t.getBus().getServices().stream()
                    .map(Services::getName).sorted().toList();
            vm.setAmenities(am);
        } else {
            vm.setAmenities(List.of());
        }

        // booked/remaining
        long booked = bookingRepo.sumBookedSeats(t.getId());
        vm.setBookedSeats(booked);
        vm.setRemainingSeats((vm.getTotalSeats() != null) ? vm.getTotalSeats() - booked : 0);

        // rating
        vm.setAvgRating(reviewRepo.avgRating(t.getId()));
        vm.setReviewsCount(reviewRepo.countByTripId(t.getId()));
        return vm;
    }

    public Page<ReviewVM> getReviews(Integer tripId, Pageable pageable) {
        return reviewRepo.findByTripIdOrderByCreatedDateDesc(tripId, pageable)
                .map(r -> {
                    ReviewVM v = new ReviewVM();
                    v.setUsername(r.getUsername());
                    v.setRating(r.getRating());
                    v.setComment(r.getComment());
                    v.setCreatedDate(r.getCreatedDate());
                    return v;
                });
    }

    public MyTripsVM listForUser(String userName) {
        User user = userRepository.findByUsername(userName).orElseThrow(() -> new EntityNotFoundException("User not found"));
        var all = bookingRepo.findAllWithTripByUser(user.getId());
        var nowDate = LocalDate.now();
        var nowTime = LocalTime.now();

        List<MyTripItem> current = new ArrayList<>();
        List<MyTripItem> past = new ArrayList<>();
        List<MyTripItem> canceled = new ArrayList<>();

        for (var b : all) {
            var t = b.getTrip();
            var item = new MyTripItem(
                    b.getId(), b.getStatus(), b.getTotalAmount(),
                    t.getCode(), t.getId(), t.getRoute(),
                    t.getPickupPoint(), t.getDropoffPoint(),
                    t.getDepartDate(), t.getDepartTime(),
                    t.getDurationMinutes(), t.getPrice(),
                    t.getImagePath(),
                    b.getSeats().stream().map(BookingSeat::getSeatNumber).toList()
            );

            if (b.getStatus() == BookingStatus.CANCELED) {
                canceled.add(item);
                continue;
            }
            // xác định đã đi
            boolean passed = t.getDepartDate().isBefore(nowDate)
                    || (t.getDepartDate().isEqual(nowDate) && t.getDepartTime().isBefore(nowTime));

            if (passed) {
                past.add(item);
            } else {
                current.add(item);
            }
        }
        // sắp xếp: gần nhất lên đầu
        Comparator<MyTripItem> cmp = Comparator
                .comparing(MyTripItem::departDate)
                .thenComparing(MyTripItem::departTime);
        current.sort(cmp);
        past.sort(cmp);
        canceled.sort(cmp);
        return new MyTripsVM(current, past, canceled);
    }

    @Transactional
    public void cancel(Integer bookingId, String userName, String reason) {
        User user = userRepository.findByUsername(userName).orElseThrow(() -> new EntityNotFoundException("User not found"));
        var b = bookingRepo.findByIdAndUserId(bookingId, user.getId())
                .orElseThrow(() -> new NoSuchElementException("Không thấy đơn đặt chỗ"));
        if (b.getStatus() == BookingStatus.CANCELED || b.getStatus() == BookingStatus.COMPLETED) {
            return; // bỏ qua
        }
        // đổi trạng thái
        b.setStatus(BookingStatus.CANCELED);

        // trả ghế
        if (b.getSeats() != null && !b.getSeats().isEmpty()) {
            bookingSeatService.releaseSeats(b.getTrip().getId(),
                    b.getSeats().stream().map(BookingSeat::getSeatNumber).toList());
        }

        // tùy bạn: lưu log lý do hủy
        // bookingCancelLogRepo.save(new BookingCancelLog(... reason ...));

        // nếu đã thanh toán -> refund (stub)
        if (b.getStatus() == BookingStatus.PAID) {
            paymentService.requestRefund(b.getId(), reason); // tự implement
        }
    }

    private TripResponse toResponse(Trip t) {
        TripResponse r = new TripResponse();
        r.setId(t.getId());
        r.setCode(t.getCode());
        r.setDriverName(t.getDriverName());
        r.setAssistantName(t.getAssistantName());
        r.setBusId(t.getBus().getId());
        r.setBusPlate(t.getBus().getPlateNumber());
        r.setRoute(t.getRoute());
        r.setPickupPoint(t.getPickupPoint());
        r.setDropoffPoint(t.getDropoffPoint());
        r.setDepartDate(t.getDepartDate());
        r.setDepartTime(t.getDepartTime());
        r.setDurationMinutes(t.getDurationMinutes());
        r.setPrice(t.getPrice());
        r.setTotalSeats(t.getBus().getTotalSeats());
        // lấy ảnh
        r.setImageName(t.getImageName());
        r.setImagePath(t.getImagePath());
        return r;
    }
}
