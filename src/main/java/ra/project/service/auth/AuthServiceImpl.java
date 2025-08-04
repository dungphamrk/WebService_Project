package ra.project.service.auth;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.JavaMailSenderImpl;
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
import ra.project.model.enums.*;
import ra.project.repository.RoleRepository;
import ra.project.repository.UserRepository;
import ra.project.security.jwt.JWTProvider;
import ra.project.security.principal.UserPrincipal;
import ra.project.service.cloudinary.CloudinaryService;


import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;

@Service
@Slf4j
public class AuthServiceImpl implements AuthService {
    @Autowired
    private UserRepository userRepository;

    @Autowired
    private CloudinaryService cloudinaryService;
    private final PasswordEncoder passwordEncoder =  new BCryptPasswordEncoder();
    @Autowired
    private RoleRepository roleRepository;
    @Autowired
    private JWTProvider jwtProvider;
    @Autowired
    private AuthenticationManager authenticationManager;

    private final JavaMailSender mailSender =  new JavaMailSenderImpl();

    @Override
    public void sendVerificationEmail(String username, String email) {
        // Tạo JWT token
        String token = jwtProvider.generateToken(username);

//        // Link verify
//        String link = appUrl + "/api/auth/verify?token=" + token;

        // Gửi mail
        SimpleMailMessage mailMessage = new SimpleMailMessage();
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
        Authentication authentication = null;
        try{
            authentication = authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(userLogin.getUsername(),userLogin.getPassword()));
        }catch(AuthenticationException e){
            log.error("Sai username hoac password!");
        }

        assert authentication != null;
        UserPrincipal userDetails = (UserPrincipal) authentication.getPrincipal();
        String token = jwtProvider.generateToken(userDetails.getUsername());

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
    public void verifyEmail(String token) {
        // 1. Kiểm tra token hợp lệ
        if (!jwtProvider.validateToken(token)) {
            throw new NoSuchElementException("Invalid or expired verification token");
        }
        // 2. Lấy username từ token
        String username = jwtProvider.getUsernameFromToken(token);

        // 3. Tìm user trong DB
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new NoSuchElementException("User not found"));

        // 4. Cập nhật trạng thái verify
        user.setIsVerify(VerificationStatus.VERIFIED);
        userRepository.save(user);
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

        user.setFullname(userUpdateRequest.getFullname());
        user.setAddress(userUpdateRequest.getAddress());
        user.setPhone(userUpdateRequest.getPhone());
        if (userUpdateRequest.getAvatar() != null && !userUpdateRequest.getAvatar().isEmpty()) {
            try {
                String imageUrl = cloudinaryService.uploadFile(userUpdateRequest.getAvatar());
                user.setAvatar(imageUrl);
            } catch (IOException e) {
                throw new RuntimeException("Tải ảnh lên thất bại", e);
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
