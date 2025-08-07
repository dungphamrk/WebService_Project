package ra.project.controller;

import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import ra.project.model.dto.request.auth.*;
import ra.project.model.dto.request.auth.UserUpdateRequest;
import ra.project.model.dto.response.APIResponse;
import ra.project.model.dto.response.DataResponse;
import ra.project.model.dto.response.JWTResponse;
import ra.project.model.entity.User;
import ra.project.security.principal.UserPrincipal;
import ra.project.service.auth.AuthService;

import java.time.LocalDateTime;
import java.util.Collections;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private AuthService authService;

    /**
     * Đăng ký tài khoản mới
     */

    @PostMapping("/register")
    @Transactional
    public ResponseEntity<APIResponse<User>> registerUser(@Valid @RequestBody UserRegister userRegister) {
        User registeredUser = authService.registerUser(userRegister);
        authService.sendVerificationEmail(userRegister.getUsername(), userRegister.getEmail());
        DataResponse<User> dataResponse = new DataResponse<>(
                Collections.singletonList(registeredUser),
                null
        );

        return buildResponse(true, "User registered successfully, check your email to verify", dataResponse, HttpStatus.CREATED);
    }

    /**
     * Đăng nhập, trả về JWT
     */
    @PostMapping("/login")
    public ResponseEntity<APIResponse<JWTResponse>> login(@Valid @RequestBody UserLogin userLogin) {
        JWTResponse jwtResponse = authService.login(userLogin);

        DataResponse<JWTResponse> dataResponse = new DataResponse<>(
                Collections.singletonList(jwtResponse),
                null
        );

        return buildResponse(true, "Login successful", dataResponse, HttpStatus.OK);
    }

    /**
     * Xác thực email bằng token
     */
    @PostMapping("/verify")
    public ResponseEntity<APIResponse<String>> verifyEmail(@RequestBody VerifyEmailRequest verifyEmailRequest) {
        authService.verifyEmail(verifyEmailRequest.getOtp(), verifyEmailRequest.getEmail());

        DataResponse<String> dataResponse = new DataResponse<>(
                Collections.singletonList("Email verified successfully"),
                null
        );

        return buildResponse(true, "Email verification successful", dataResponse, HttpStatus.OK);
    }

    /**
     * Lấy thông tin hồ sơ người dùng
     */
    @GetMapping("/profile")
    public ResponseEntity<APIResponse<User>> getProfile(@AuthenticationPrincipal UserPrincipal userPrincipal) {
        String username = userPrincipal.getUsername();
        User user = authService.getUserProfile(username);

        DataResponse<User> dataResponse = new DataResponse<>(
                Collections.singletonList(user),
                null
        );

        return buildResponse(true, "Profile retrieved successfully", dataResponse, HttpStatus.OK);
    }

    /**
     * Cập nhật hồ sơ người dùng
     */
    @PutMapping("/profile")
    public ResponseEntity<APIResponse<User>> updateProfile(
            @Valid @ModelAttribute UserUpdateRequest userUpdateRequest,
            @AuthenticationPrincipal UserPrincipal userPrincipal
    ) {
        String username = userPrincipal.getUsername();
        User updatedUser = authService.updateUserProfile(username, userUpdateRequest);

        DataResponse<User> dataResponse = new DataResponse<>(
                Collections.singletonList(updatedUser),
                null
        );

        return buildResponse(true, "Profile updated successfully", dataResponse, HttpStatus.OK);
    }

    /**
     * Đổi mật khẩu
     */
    @PutMapping("/change-password")
    public ResponseEntity<APIResponse<String>> changePassword(
            @Valid @RequestBody ChangePasswordRequest changePasswordRequest,
            Authentication authentication
    ) {
        String username = authentication.getName();
        authService.changePassword(username, changePasswordRequest);

        DataResponse<String> dataResponse = new DataResponse<>(
                Collections.singletonList("Password changed successfully"),
                null
        );

        return buildResponse(true, "Password changed successfully", dataResponse, HttpStatus.OK);
    }


    private <T> ResponseEntity<APIResponse<T>> buildResponse(
            boolean success,
            String message,
            DataResponse<T> data,
            HttpStatus status
    ) {
        APIResponse<T> response = new APIResponse<>(
                success,
                message,
                data,
                null,
                LocalDateTime.now()
        );
        return new ResponseEntity<>(response, status);
    }
}
