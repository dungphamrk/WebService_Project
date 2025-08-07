package ra.project.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import ra.project.model.dto.response.APIResponse;
import ra.project.model.dto.response.DataResponse;
import ra.project.model.dto.response.report.InventoryProductResponse;
import ra.project.model.dto.response.report.RevenueReportResponse;
import ra.project.model.dto.response.report.SalesSummaryResponse;
import ra.project.model.dto.response.report.TopProductResponse;
import ra.project.service.report.ReportService;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;

@RestController
@RequestMapping("/api/reports")
public class ReportController {

    @Autowired
    private ReportService reportService;

    @GetMapping("/sales-summary")
    public ResponseEntity<APIResponse<SalesSummaryResponse>> getSalesSummary(
            @RequestParam(defaultValue = "month") String period) {
        SalesSummaryResponse summary = reportService.getSalesSummary(period);
        DataResponse<SalesSummaryResponse> dataResponse = new DataResponse<>(Collections.singletonList(summary), null);
        APIResponse<SalesSummaryResponse> apiResponse = new APIResponse<>(
                true,
                "Sales summary retrieved successfully",
                dataResponse,
                Collections.emptyList(),
                LocalDateTime.now()
        );
        return new ResponseEntity<>(apiResponse, HttpStatus.OK);
    }

    @GetMapping("/top-products")
    public ResponseEntity<APIResponse<TopProductResponse>> getTopProducts(
            @RequestParam(defaultValue = "5") int limit) {
        List<TopProductResponse> topProducts = reportService.getTopProducts(limit);
        DataResponse<TopProductResponse> dataResponse = new DataResponse<>(topProducts, null);
        APIResponse<TopProductResponse> apiResponse = new APIResponse<>(
                true,
                "Top products retrieved successfully",
                dataResponse,
                Collections.emptyList(),
                LocalDateTime.now()
        );
        return new ResponseEntity<>(apiResponse, HttpStatus.OK);
    }

    @GetMapping("/revenue")
    public ResponseEntity<APIResponse<RevenueReportResponse>> getRevenueReport(
            @RequestParam LocalDate startDate,
            @RequestParam LocalDate endDate) {
        RevenueReportResponse revenue = reportService.getRevenueInPeriod(startDate, endDate);
        DataResponse<RevenueReportResponse> dataResponse = new DataResponse<>(Collections.singletonList(revenue), null);
        APIResponse<RevenueReportResponse> apiResponse = new APIResponse<>(
                true,
                "Revenue report retrieved successfully",
                dataResponse,
                Collections.emptyList(),
                LocalDateTime.now()
        );
        return new ResponseEntity<>(apiResponse, HttpStatus.OK);
    }

    @GetMapping("/inventory")
    public ResponseEntity<APIResponse<InventoryProductResponse>> getInventoryReport() {
        List<InventoryProductResponse> inventory = reportService.getInventoryReport();
        DataResponse<InventoryProductResponse> dataResponse = new DataResponse<>(inventory, null);
        APIResponse<InventoryProductResponse> apiResponse = new APIResponse<>(
                true,
                "Inventory report retrieved successfully",
                dataResponse,
                Collections.emptyList(),
                LocalDateTime.now()
        );
        return new ResponseEntity<>(apiResponse, HttpStatus.OK);
    }
}