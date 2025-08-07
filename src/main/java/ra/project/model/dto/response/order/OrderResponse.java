package ra.project.model.dto.response.order;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import ra.project.model.enums.OrderStatus;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class OrderResponse{
    private Integer id;
    private BigDecimal totalPrice;
    private String shippingAddress;
    private LocalDate createdAt;
    private OrderStatus orderStatus;
    private List<OrderItemResponse> items;
}
