package ra.project.model.dto.response.report;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class SalesSummaryResponse {
    private BigDecimal totalSales;
    private BigDecimal totalRevenue;
    private int totalPaidInvoices;
    private int totalOrders;
}
