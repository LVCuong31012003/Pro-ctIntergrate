package management.garage.app.dto.response;

import org.springframework.data.domain.Page;

import java.util.List;

public record BookingAdminPageVM(
        List<BookingAdminRow> items,
        int page,            // 0-based
        int size,
        long totalElements,
        int totalPages,
        String q,
        String sort,         // field
        String dir   // asc/desc// string để bind form
) {
    public static BookingAdminPageVM from(Page<BookingAdminRow> pageData, String q, String sort, String dir) {
        return new BookingAdminPageVM(
                pageData.getContent(),
                pageData.getNumber(),
                pageData.getSize(),
                pageData.getTotalElements(),
                pageData.getTotalPages(),
                q, sort, dir
        );
    }
}