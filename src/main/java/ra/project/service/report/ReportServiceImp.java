package ra.project.service.report;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import ra.project.model.dto.request.report.SalesSummary;
import ra.project.model.dto.request.report.TopProductReport;
import ra.project.model.entity.Invoice;
import ra.project.model.entity.OrderItem;
import ra.project.repository.InvoiceRepository;
import ra.project.repository.OrderItemRepository;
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

    @Override
    public SalesSummary getSalesSummary(String period) {
        LocalDate endDate = LocalDate.now();
        LocalDate startDate = switch (period.toLowerCase()) {
            case "week" -> endDate.minusDays(7);
            case "month" -> endDate.minusMonths(1);
            case "quarter" -> endDate.minusMonths(3);
            case "year" -> endDate.minusYears(1);
            default -> throw new IllegalArgumentException("Invalid period: " + period);
        };

        List<Invoice> invoices = invoiceRepository.findByCreatedAtBetween(startDate, endDate);
        BigDecimal totalSales = invoices.stream()
                .filter(invoice -> invoice.getStatus() == ra.project.model.enums.InvoiceStatus.PAID)
                .map(Invoice::getTotalAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return new SalesSummary(period, totalSales, invoices.size());
    }

    @Override
    public List<TopProductReport> getTopProducts(int limit) {
        List<OrderItem> orderItems = orderItemRepository.findAll();
        return orderItems.stream()
                .collect(Collectors.groupingBy(
                        OrderItem::getProduct,
                        Collectors.summingInt(OrderItem::getQuantity)))
                .entrySet().stream()
                .map(entry -> new TopProductReport(
                        entry.getKey().getName(),
                        entry.getValue(),
                        entry.getKey().getPrice().multiply(BigDecimal.valueOf(entry.getValue()))))
                .sorted((a, b) -> b.getQuantity().compareTo(a.getQuantity()))
                .limit(limit)
                .collect(Collectors.toList());
    }

    @Override
    public SalesSummary getRevenueReport(LocalDate startDate, LocalDate endDate) {
        List<Invoice> invoices = invoiceRepository.findByCreatedAtBetween(startDate, endDate);
        BigDecimal totalRevenue = invoices.stream()
                .filter(invoice -> invoice.getStatus() == ra.project.model.enums.InvoiceStatus.PAID)
                .map(Invoice::getTotalAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        return new SalesSummary("custom", totalRevenue, invoices.size());
    }

    @Override
    public List<TopProductReport> getInventoryReport() {
        return productRepository.findAll().stream()
                .map(product -> new TopProductReport(
                        product.getName(),
                        product.getStock(),
                        product.getPrice().multiply(BigDecimal.valueOf(product.getStock()))))
                .collect(Collectors.toList());
    }
}