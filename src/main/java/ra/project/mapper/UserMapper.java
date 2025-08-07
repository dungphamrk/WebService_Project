package ra.project.mapper;

import ra.project.model.dto.response.user.UserResponse;
import ra.project.model.entity.User;

import java.util.stream.Collectors;

public class UserMapper {
    public static UserResponse toResponse(User user) {
        if (user == null) return null;

        return UserResponse.builder()
                .id(user.getId())
                .username(user.getUsername())
                .email(user.getEmail())
                .fullname(user.getFullname())
                .avatar(user.getAvatar())
                .phone(user.getPhone())
                .address(user.getAddress())
                .status(user.getStatus())
                .isLogin(user.getIsLogin())
                .isVerify(user.getIsVerify())
                .createdAt(user.getCreatedAt())
                .updatedAt(user.getUpdatedAt())
                .roles(user.getRoles() != null ?
                        user.getRoles().stream().map(role -> role.getName()).collect(Collectors.toList())
                        : null)
                .build();
    }
}
