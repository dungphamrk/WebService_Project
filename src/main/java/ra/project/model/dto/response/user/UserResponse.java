package ra.project.model.dto.response.user;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import ra.project.model.enums.RoleName;
import ra.project.model.enums.UserStatus;
import ra.project.model.enums.LoginState;
import ra.project.model.enums.VerificationStatus;

import java.time.LocalDate;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserResponse {
    private Integer id;
    private String username;
    private String email;
    private String fullname;
    private String avatar;
    private String phone;
    private String address;
    private UserStatus status;
    private LoginState isLogin;
    private VerificationStatus isVerify;
    private LocalDate createdAt;
    private LocalDate updatedAt;
    private List<RoleName> roles;
}
