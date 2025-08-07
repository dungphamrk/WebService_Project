package ra.project.service.auth;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import ra.project.model.dto.request.auth.ChangePasswordRequest;
import ra.project.model.dto.request.auth.UserLogin;
import ra.project.model.dto.request.auth.UserRegister;
import ra.project.model.dto.request.auth.UserUpdateRequest;
import ra.project.model.dto.response.JWTResponse;
import ra.project.model.entity.Role;
import ra.project.model.entity.User;
import ra.project.model.entity.VerificationToken;
import ra.project.model.enums.*;
import ra.project.repository.RoleRepository;
import ra.project.repository.UserRepository;
import ra.project.repository.VerificationTokenRepository;
import ra.project.security.jwt.JWTProvider;
import ra.project.security.principal.UserPrincipal;
import ra.project.service.cloudinary.CloudinaryService;


import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;

@Service
@Slf4j
public class AuthServiceImpl implements AuthService {
    @Autowired
    private UserRepository userRepository;

    @Autowired
    private VerificationTokenRepository verificationTokenRepository;

    @Autowired
    private CloudinaryService cloudinaryService;
    private final PasswordEncoder passwordEncoder =  new BCryptPasswordEncoder();

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private JWTProvider jwtProvider;

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private JavaMailSender mailSender ;

    @Override
    public void sendVerificationEmail(String username, String email) {
        // Tạo JWT token
        String token = jwtProvider.generateToken(username);

//        // Link verify
//        String link = appUrl + "/api/auth/verify?token=" + token;

        // Gửi mail
        SimpleMailMessage mailMessage = new SimpleMailMessage();
        VerificationToken verifyToken = new VerificationToken();
        verifyToken.setEmail(email);
        verifyToken.setOtp(token);
        verifyToken.setExpiryTime(LocalDateTime.now().plusMinutes(10));
        verificationTokenRepository.save(verifyToken);

        mailMessage.setTo(email);
        mailMessage.setSubject("Xác nhận email");
        mailMessage.setText("Đây là token của bạn: " + token);

        mailSender.send(mailMessage);
    }

    @Override
    public User registerUser(UserRegister userRegister) {
        User user = User.builder()
                .username(userRegister.getUsername())
                .password(passwordEncoder.encode(userRegister.getPassword()))
                .fullname(userRegister.getFullname())
                .address(userRegister.getAddress())
                .email(userRegister.getEmail())
                .phone(userRegister.getPhone())
                // Giá trị mặc định
                .status(UserStatus.ACTIVE)
                .isLogin(LoginState.LOGGED_OUT)
                .isVerify(VerificationStatus.NOT_VERIFIED)
                .isDeleted(DeletionStatus.ACTIVE)
                .createdAt(LocalDate.now())
                .roles(mapRoleStringToRole(List.of("ROLE_CUSTOMER")))
                .build();
        return userRepository.save(user);
    }

    @Override
    public JWTResponse login(UserLogin userLogin) {
        Authentication authentication;
        try {
            authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            userLogin.getUsername(),
                            userLogin.getPassword()
                    )
            );
        } catch (AuthenticationException e) {
            // Khi username hoặc password sai
            throw new RuntimeException("Invalid username or password");
        }

        // Lấy thông tin user principal
        UserPrincipal userDetails = (UserPrincipal) authentication.getPrincipal();
        User currentUser = userRepository.findByUsername(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (currentUser.getIsVerify() == VerificationStatus.NOT_VERIFIED) {
            throw new RuntimeException(
                    "Your account has not been verified. Please verify your email before logging in."
            );
        }

        String token = jwtProvider.generateToken(userDetails.getUsername());

        currentUser.setIsLogin(LoginState.LOGGED_IN);
        userRepository.save(currentUser);

        return JWTResponse.builder()
                .username(userDetails.getUsername())
                .fullname(userDetails.getUser().getFullname())
                .email(userDetails.getUser().getEmail())
                .phone(userDetails.getUser().getPhone())
                .avatar(userDetails.getUser().getAvatar())
                .authorities(userDetails.getAuthorities())
                .token(token)
                .build();
    }


    private List<Role> mapRoleStringToRole(List<String> roles) {
        List<Role> roleList = new ArrayList<>();

        if(roles!=null && !roles.isEmpty()){
            roles.forEach(role->{
               switch (role){
                   case "ROLE_ADMIN":
                       roleList.add(roleRepository.findByName(RoleName.ROLE_ADMIN).orElseThrow(()-> new NoSuchElementException("Khong ton tai role_admin")));
                       break;
                   case "ROLE_SALES":
                       roleList.add(roleRepository.findByName(RoleName.ROLE_SALES).orElseThrow(()-> new NoSuchElementException("Khong ton tai role_sales")));
                       break;
                   case "ROLE_CUSTOMER":
                       roleList.add(roleRepository.findByName(RoleName.ROLE_CUSTOMER).orElseThrow(()-> new NoSuchElementException("Khong ton tai role_customer")));
                       break;
                   default:
                       roleList.add(roleRepository.findByName(RoleName.ROLE_CUSTOMER).orElseThrow(()-> new NoSuchElementException("Khong ton tai role_customer")));
               }
            });
        }else{
            roleList.add(roleRepository.findByName(RoleName.ROLE_CUSTOMER).orElseThrow(()-> new NoSuchElementException("Khong ton tai role_customer")));
        }
        return roleList;
    }

    @Override
    public void verifyEmail(String otp, String email) {
        VerificationToken token = verificationTokenRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("OTP not found"));

        if (token.getExpiryTime().isBefore(LocalDateTime.now())) {
            throw new RuntimeException("OTP expired");
        }

        if (!token.getOtp().equals(otp)) {
            throw new RuntimeException("OTP incorrect");
        }

        // Update trạng thái user
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
        user.setIsVerify(VerificationStatus.VERIFIED);
        userRepository.save(user);
        verificationTokenRepository.delete(token);
    }

    @Override
    public User getUserProfile(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new NoSuchElementException("User not found"));
    }

    @Override
    public User updateUserProfile(String username, UserUpdateRequest userUpdateRequest) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new NoSuchElementException("User not found"));

        // Cập nhật email nếu được gửi và khác email cũ
        if (userUpdateRequest.getEmail() != null && !userUpdateRequest.getEmail().isBlank()) {
            String newEmail = userUpdateRequest.getEmail().trim();
            if (!newEmail.equals(user.getEmail())) {
                // Kiểm tra email trùng
                if (userRepository.existsByEmail(newEmail)) {
                    throw new IllegalArgumentException("Email is already in use");
                }
                user.setEmail(newEmail);
            }
        }

        // Cập nhật fullname nếu được gửi
        if (userUpdateRequest.getFullname() != null && !userUpdateRequest.getFullname().isBlank()) {
            user.setFullname(userUpdateRequest.getFullname().trim());
        }

        // Cập nhật address nếu được gửi
        if (userUpdateRequest.getAddress() != null && !userUpdateRequest.getAddress().isBlank()) {
            user.setAddress(userUpdateRequest.getAddress().trim());
        }

        // Cập nhật phone nếu được gửi
        if (userUpdateRequest.getPhone() != null && !userUpdateRequest.getPhone().isBlank()) {
            user.setPhone(userUpdateRequest.getPhone().trim());
        }

        // Cập nhật avatar nếu được gửi
        if (userUpdateRequest.getAvatar() != null && !userUpdateRequest.getAvatar().isEmpty()) {
            try {
                String imageUrl = cloudinaryService.uploadFile(userUpdateRequest.getAvatar());
                user.setAvatar(imageUrl);
            } catch (IOException e) {
                throw new RuntimeException("Failed to upload avatar", e);
            }
        }

        return userRepository.save(user);
    }


    @Override
    public void changePassword(String username, ChangePasswordRequest changePasswordRequest) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new NoSuchElementException("User not found"));

        // Kiểm tra mật khẩu cũ
        if (!passwordEncoder.matches(changePasswordRequest.getCurrentPassword(), user.getPassword())) {
            throw new IllegalArgumentException("Old password is incorrect");
        }

        // Cập nhật mật khẩu mới
        user.setPassword(passwordEncoder.encode(changePasswordRequest.getNewPassword()));
        userRepository.save(user);
    }

}
