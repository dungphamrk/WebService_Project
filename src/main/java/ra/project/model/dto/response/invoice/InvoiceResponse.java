package ra.project.model.dto.response.invoice;

import lombok.Builder;
import lombok.Data;
import ra.project.model.enums.InvoiceStatus;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@Builder
public class InvoiceResponse {
    private Integer id;
    private Integer orderId;
    private InvoiceStatus status;
    private BigDecimal totalAmount;
    private LocalDate createdAt;
    private LocalDate updatedAt;
}
