package ra.project.model.dto.request.report;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class SalesSummary {
    private String period;
    private BigDecimal totalSales;
    private int totalOrders;

    public SalesSummary(String period, BigDecimal totalSales, int totalOrders) {
        this.period = period;
        this.totalSales = totalSales;
        this.totalOrders = totalOrders;
    }
}
