package management.garage.app.service;

import jakarta.persistence.EntityNotFoundException;
import management.garage.app.entity.BusStatus;
import management.garage.app.entity.BusType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import management.garage.app.dto.request.BusRequest;
import management.garage.app.dto.response.BusResponse;
import management.garage.app.entity.Bus;
import management.garage.app.entity.Services;
import management.garage.app.repository.BusRepository;
import management.garage.app.repository.ServicesRepository;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class BusService {
    private final BusRepository busRepository;
    private final ServicesRepository servicesRepository;

    @Transactional
    public BusResponse create(BusRequest dto) {
        busRepository.findByPlateNumber(dto.getPlateNumber())
                .ifPresent(x -> {
                    throw new IllegalArgumentException("Biển số đã tồn tại: " + dto.getPlateNumber());
                });

        var bus = Bus.builder()
                .plateNumber(dto.getPlateNumber().trim())
                .busType(dto.getBusType())
                .status(dto.getStatus())
                .totalSeats(dto.getTotalSeats())
                .note(dto.getNote())
                .services(loadServices(dto.getServiceCodes()))
                .build();

        bus = busRepository.save(bus);
        return toResponse(bus);
    }

    @Transactional
    public BusResponse update(Integer id, BusRequest dto) {
        var bus = busRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Không tìm thấy bus id=" + id));

        if (!bus.getPlateNumber().equals(dto.getPlateNumber())) {
            busRepository.findByPlateNumber(dto.getPlateNumber())
                    .ifPresent(x -> {
                        throw new IllegalArgumentException("Biển số đã tồn tại: " + dto.getPlateNumber());
                    });
        }

        bus.setPlateNumber(dto.getPlateNumber().trim());
        bus.setBusType(dto.getBusType());
        bus.setStatus(dto.getStatus());
        bus.setTotalSeats(dto.getTotalSeats());
        bus.setNote(dto.getNote());
        bus.setServices(loadServices(dto.getServiceCodes()));

        return toResponse(bus);
    }
    @Transactional
    public BusResponse get(Integer id) {
        return busRepository.findById(id).map(this::toResponse)
                .orElseThrow(() -> new EntityNotFoundException("Không tìm thấy bus id=" + id));
    }

    @Transactional
    public Page<BusResponse> list(String q,  Pageable pageable) {
        return busRepository.search(q, pageable).map(this::toResponse);
    }

    @Transactional
    public void softDelete(Integer id) {
        var bus = busRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Không tìm thấy bus id=" + id));
        bus.setStatus(BusStatus.DELETED);
    }
    // map Entity -> BusResponse
    private BusResponse toResponse(Bus b) {
        var res = new BusResponse();
        res.setId(b.getId());
        res.setPlateNumber(b.getPlateNumber());
        res.setBusType(b.getBusType());
        res.setTotalSeats(b.getTotalSeats());
        res.setStatus(b.getStatus());
        res.setNote(b.getNote());
        res.setServices(b.getServices().stream().map(Services::getName).sorted().toList());
        res.setCreatedAt(b.getCreatedAt());
        return res;
    }

    private Set<Services> loadServices(List<String> codes) {
        if (codes == null || codes.isEmpty()) return new HashSet<>();
        return new HashSet<>(servicesRepository.findByCodeIn(codes));
    }
}
