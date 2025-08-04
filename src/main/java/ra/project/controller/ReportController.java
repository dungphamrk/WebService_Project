package ra.project.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import ra.project.model.dto.request.report.SalesSummary;
import ra.project.model.dto.request.report.TopProductReport;
import ra.project.model.dto.response.APIResponse;
import ra.project.model.dto.response.DataResponse;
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
    public ResponseEntity<APIResponse<SalesSummary>> getSalesSummary(@RequestParam String period) {
        SalesSummary summary = reportService.getSalesSummary(period);
        DataResponse<SalesSummary> dataResponse = new DataResponse<>(Collections.singletonList(summary), null);
        APIResponse<SalesSummary> apiResponse = new APIResponse<>(
                true,
                "Sales summary retrieved successfully",
                dataResponse,
                Collections.emptyList(),
                LocalDateTime.now()
        );
        return new ResponseEntity<>(apiResponse, HttpStatus.OK);
    }

    @GetMapping("/top-products")
    public ResponseEntity<APIResponse<TopProductReport>> getTopProducts(@RequestParam(defaultValue = "5") int limit) {
        List<TopProductReport> topProducts = reportService.getTopProducts(limit);
        DataResponse<TopProductReport> dataResponse = new DataResponse<>(topProducts, null);
        APIResponse<TopProductReport> apiResponse = new APIResponse<>(
                true,
                "Top products retrieved successfully",
                dataResponse,
                Collections.emptyList(),
                LocalDateTime.now()
        );
        return new ResponseEntity<>(apiResponse, HttpStatus.OK);
    }

    @GetMapping("/revenue")
    public ResponseEntity<APIResponse<SalesSummary>> getRevenueReport(
            @RequestParam LocalDate startDate,
            @RequestParam LocalDate endDate) {
        SalesSummary revenue = reportService.getRevenueReport(startDate, endDate);
        DataResponse<SalesSummary> dataResponse = new DataResponse<>(Collections.singletonList(revenue), null);
        APIResponse<SalesSummary> apiResponse = new APIResponse<>(
                true,
                "Revenue report retrieved successfully",
                dataResponse,
                Collections.emptyList(),
                LocalDateTime.now()
        );
        return new ResponseEntity<>(apiResponse, HttpStatus.OK);
    }

    @GetMapping("/inventory")
    public ResponseEntity<APIResponse<TopProductReport>> getInventoryReport() {
        List<TopProductReport> inventory = reportService.getInventoryReport();
        DataResponse<TopProductReport> dataResponse = new DataResponse<>(inventory, null);
        APIResponse<TopProductReport> apiResponse = new APIResponse<>(
                true,
                "Inventory report retrieved successfully",
                dataResponse,
                Collections.emptyList(),
                LocalDateTime.now()
        );
        return new ResponseEntity<>(apiResponse, HttpStatus.OK);
    }
}