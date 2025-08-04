package ra.project.model.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import ra.project.model.enums.OrderStatus;
import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrderDTO {
    @NotNull(message = "User ID cannot be null")
    private Integer userId;

    @NotNull(message = "Order status cannot be null")
    private OrderStatus status;

    @NotBlank(message = "Shipping address cannot be blank")
    private String shippingAddress;

    private String internalNotes;

    @NotNull(message = "Total price cannot be null")
    private BigDecimal totalPrice;

    @JsonFormat(pattern = "dd/MM/yyyy")
    private LocalDate createdAt;

    @JsonFormat(pattern = "dd/MM/yyyy")
    private LocalDate updatedAt;
}