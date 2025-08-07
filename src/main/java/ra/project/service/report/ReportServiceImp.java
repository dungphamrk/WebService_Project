package ra.project.service.report;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import ra.project.model.dto.response.report.*;
import ra.project.model.entity.Invoice;
import ra.project.model.entity.OrderItem;
import ra.project.model.entity.Product;
import ra.project.model.enums.DeletionStatus;
import ra.project.model.enums.InvoiceStatus;
import ra.project.repository.InvoiceRepository;
import ra.project.repository.OrderItemRepository;
import ra.project.repository.OrderRepository;
import ra.project.repository.ProductRepository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ReportServiceImp implements ReportService {

    @Autowired
    private InvoiceRepository invoiceRepository;

    @Autowired
    private OrderItemRepository orderItemRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private OrderRepository orderRepository;


    @Override
    public SalesSummaryResponse getSalesSummary(String period) {
        LocalDate now = LocalDate.now();
        LocalDate start;
        switch (period.toLowerCase()) {
            case "week" -> start = now.minusWeeks(1);
            case "month" -> start = now.minusMonths(1);
            case "quarter" -> start = now.minusMonths(3);
            case "year" -> start = now.minusYears(1);
            default -> throw new IllegalArgumentException("Invalid period");
        }
        BigDecimal totalRevenue = invoiceRepository.sumRevenueInPeriod(start, now);
        int totalPaidInvoices = (int) invoiceRepository.findAll().stream()
                .filter(i -> i.getStatus() == InvoiceStatus.PAID && !i.getCreatedAt().isBefore(start))
                .count();
        int totalOrders = (int) orderRepository.findAll().stream()
                .filter(o -> !o.getCreatedAt().isBefore(start)).count();
        return new SalesSummaryResponse(null, totalRevenue, totalPaidInvoices, totalOrders);
    }

    @Override
    public List<TopProductResponse> getTopProducts(int limit) {
        List<Object[]> results = orderItemRepository.topSellingProducts(PageRequest.of(0, limit));
        return results.stream().map(obj -> {
            Product product = (Product) obj[0];
            Long quantitySold = (Long) obj[1];
            return new TopProductResponse(product.getId(), product.getName(), quantitySold);
        }).collect(Collectors.toList());
    }

    @Override
    public RevenueReportResponse getRevenueInPeriod(LocalDate start, LocalDate end) {
        List<Object[]> revenues = invoiceRepository.revenueByMonth(start, end);
        List<RevenueByTime> dtos = revenues.stream()
                .map(obj -> new RevenueByTime("Tháng " + obj[0], (BigDecimal) obj[1]))
                .collect(Collectors.toList());
        return new RevenueReportResponse(dtos);
    }

    @Override
    public List<InventoryProductResponse> getInventoryReport() {
        return productRepository.findAll().stream()
                .filter(p -> p.getIsDeleted() != DeletionStatus.DELETED)
                .map(p -> new InventoryProductResponse(p.getId(), p.getName(), p.getStock()))
                .collect(Collectors.toList());
    }
}