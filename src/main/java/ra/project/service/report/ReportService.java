package ra.project.service.report;

import ra.project.model.dto.request.report.SalesSummary;
import ra.project.model.dto.request.report.TopProductReport;
import ra.project.model.dto.response.report.InventoryProductResponse;
import ra.project.model.dto.response.report.RevenueReportResponse;
import ra.project.model.dto.response.report.SalesSummaryResponse;
import ra.project.model.dto.response.report.TopProductResponse;

import java.time.LocalDate;
import java.util.List;

public interface ReportService {
    SalesSummaryResponse getSalesSummary(String period);
    List<TopProductResponse> getTopProducts(int limit);
    RevenueReportResponse getRevenueInPeriod(LocalDate start, LocalDate end);
    List<InventoryProductResponse> getInventoryReport();
}