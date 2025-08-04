package ra.project.service.report;

import ra.project.model.dto.request.report.SalesSummary;
import ra.project.model.dto.request.report.TopProductReport;

import java.time.LocalDate;
import java.util.List;

public interface ReportService {
    SalesSummary getSalesSummary(String period);
    List<TopProductReport> getTopProducts(int limit);
    SalesSummary getRevenueReport(LocalDate startDate, LocalDate endDate);
    List<TopProductReport> getInventoryReport();
}