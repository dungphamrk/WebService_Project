package ra.project.service.auth;


import ra.project.model.dto.request.auth.ChangePasswordRequest;
import ra.project.model.dto.request.auth.UserLogin;
import ra.project.model.dto.request.auth.UserRegister;
import ra.project.model.dto.request.auth.UserUpdateRequest;
import ra.project.model.dto.response.JWTResponse;
import ra.project.model.entity.User;

public interface AuthService {
    User registerUser(UserRegister userRegister);

    JWTResponse login(UserLogin userLogin);

    void verifyEmail(String otp, String email);

    User getUserProfile(String username);

    User updateUserProfile(String username, UserUpdateRequest userUpdateRequest);

    void changePassword(String username, ChangePasswordRequest changePasswordRequest);
    void sendVerificationEmail(String username, String email);
}
