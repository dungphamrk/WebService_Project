package ra.project.model.dto.request.user;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import ra.project.model.enums.DeletionStatus;
import ra.project.model.enums.LoginState;
import ra.project.model.enums.UserStatus;
import ra.project.model.enums.VerificationStatus;

import java.time.LocalDate;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserManagerUpdateRequest {

    @NotBlank(message = "Full name cannot be blank")
    @Size(max = 100, message = "Full name cannot exceed 100 characters")
    private String fullname;

    @Size(max = 15, message = "Phone cannot exceed 15 digits")
    private String phone;

    @NotBlank(message = "Address cannot be blank")
    private String address;

    @NotNull(message = "User status cannot be null")
    private UserStatus status;

    // Cho phép chỉnh roles
    @NotNull(message = "Roles cannot be null")
    private List<String> roles; // Truyền tên role (ROLE_ADMIN, ROLE_CUSTOMER, ...)

    // Cho phép chỉnh trạng thái xóa mềm
    @NotNull(message = "Deletion status cannot be null")
    private DeletionStatus isDeleted;

}
