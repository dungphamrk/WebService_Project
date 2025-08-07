package ra.project.model.dto.response.report;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class InventoryProductResponse {
    private Integer productId;
    private String name;
    private Integer stock;
}
