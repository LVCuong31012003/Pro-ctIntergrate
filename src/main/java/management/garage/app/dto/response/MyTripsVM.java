package management.garage.app.dto.response;

import java.util.List;

public record MyTripsVM(
        List<MyTripItem> current,
        List<MyTripItem> past,
        List<MyTripItem> canceled

) {}
