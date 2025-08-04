package ra.project.model.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import ra.project.model.entity.Role;
import ra.project.model.enums.DeletionStatus;
import ra.project.model.enums.LoginState;
import ra.project.model.enums.UserStatus;
import ra.project.model.enums.VerificationStatus;
import java.time.LocalDate;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserDTO {
    //Cần validate unique trong service
    @NotBlank(message = "Username cannot be blank")
    @Size(max = 100, min = 6, message = "Username must be between 6 and 100 characters")
    private String username;

    //Cần validate unique trong service
    @NotBlank(message = "Email cannot be blank")
    @Email(message = "Email must be valid")
    @Size(max = 255, message = "Email cannot exceed 255 characters")
    private String email;

    @NotBlank(message = "Full name cannot be blank")
    @Size(max = 100, message = "Full name cannot exceed 100 characters")
    private String fullname;

    @NotNull(message = "User status cannot be null")
    private UserStatus status;

    @NotNull(message = "Login state cannot be null")
    private LoginState isLogin;

    @NotBlank(message = "Password cannot be blank")
    @Size(max = 255, message = "Password cannot exceed 255 characters")
    private String password;

    @Size(max = 255, message = "Avatar URL cannot exceed 255 characters")
    private String avatar;

    // Added validation for phone format
    //Cần validate unique trong service
    @Size(max = 15, message = "Phone number cannot exceed 15 characters")
    private String phone;

    @NotBlank(message = "Address cannot be blank")
    @Size(max = 255, message = "Address cannot exceed 255 characters")
    private String address;

    @NotNull(message = "Role cannot be null")
    private List<Role> roles;

    @NotNull(message = "Verification status cannot be null")
    private VerificationStatus isVerify;

    @NotNull(message = "Deletion status cannot be null")
    private DeletionStatus isDeleted;

    @JsonFormat(pattern = "dd/MM/yyyy")
    private LocalDate createdAt;

    @JsonFormat(pattern = "dd/MM/yyyy")
    private LocalDate updatedAt;

    @JsonFormat(pattern = "dd/MM/yyyy")
    private LocalDate deletedAt;
}