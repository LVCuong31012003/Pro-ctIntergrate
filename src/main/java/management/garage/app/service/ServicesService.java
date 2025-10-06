package management.garage.app.service;

import lombok.RequiredArgsConstructor;
import management.garage.app.repository.ServicesRepository;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ServicesService {
    private final ServicesRepository servicesRepository;

}
