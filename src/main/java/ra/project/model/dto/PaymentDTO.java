package ra.project.model.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import ra.project.model.enums.PaymentMethod;
import ra.project.model.enums.PaymentStatus;
import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PaymentDTO {
    @NotNull(message = "Invoice ID cannot be null")
    private Integer invoiceId;

    @NotNull(message = "Payment method cannot be null")
    private PaymentMethod method;

    @NotNull(message = "Amount cannot be null")
    private BigDecimal amount;

    @NotNull(message = "Payment status cannot be null")
    private PaymentStatus status;

    //Cần validate unique trong service
    @NotBlank(message = "Transaction ID cannot be blank")
    @Size(max = 255, message = "Transaction ID cannot exceed 255 characters")
    private String transactionId;

    @JsonFormat(pattern = "dd/MM/yyyy")
    private LocalDate createdAt;
}