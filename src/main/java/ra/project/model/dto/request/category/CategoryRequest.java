package ra.project.model.dto.request.category;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CategoryRequest {
    @NotBlank(message = "Name cannot be blank")
    @Size(max = 255, message = "Name cannot exceed 255 characters")
    private String name;

    private String description;

    @JsonFormat(pattern = "dd/MM/yyyy")
    private LocalDate createdAt;

    @JsonFormat(pattern = "dd/MM/yyyy")
    private LocalDate updatedAt;
}
