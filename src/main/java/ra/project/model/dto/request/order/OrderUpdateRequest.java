package ra.project.model.dto.request.order;

import lombok.Data;

@Data
public class OrderUpdateRequest {
    private String shippingAddress;
    private String internalNotes;
}