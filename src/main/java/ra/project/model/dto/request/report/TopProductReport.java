package ra.project.model.dto.request.report;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class TopProductReport {
    private String productName;
    private Integer quantity;
    private BigDecimal totalValue;

    public TopProductReport(String productName, Integer quantity, BigDecimal totalValue) {
        this.productName = productName;
        this.quantity = quantity;
        this.totalValue = totalValue;
    }
}