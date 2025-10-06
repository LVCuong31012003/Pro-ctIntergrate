package management.garage.app.dto.response;

import org.springframework.data.domain.Page;

public record DashboardVM(
        // KPI
        long totalSeats,           // tổng số vé (ghế) đã bán
        long seatsLast28,          // số vé 28 ngày gần nhất
        double seatsGrowthPct,     // % tăng trưởng vé 28 ngày (vs 28 ngày trước)
        long feedbackTotal,        // tổng phản hồi
        long revenueAll,           // tổng thu nhập
        long bookingsLast28,       // booking 28 ngày gần nhất
        double revenueGrowthPct,   // % tăng trưởng doanh thu 28 ngày

        // Tables
        Page<BookingRow> recent,   // vé mới cập nhật (page nhỏ)
        Page<BookingRow> all,      // tổng các vé (search/sort/page)

        // query state
        String q,
        String sortRecent,
        String sortAll
) {}