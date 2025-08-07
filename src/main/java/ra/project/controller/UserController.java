package ra.project.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ra.project.mapper.UserMapper;
import ra.project.model.dto.request.user.UserManagerUpdateRequest;
import ra.project.model.dto.request.user.UserStatusUpdateRequest;
import ra.project.model.dto.request.auth.UserUpdateRequest;
import ra.project.model.dto.response.APIResponse;
import ra.project.model.dto.response.DataResponse;
import ra.project.model.dto.response.Pagination;
import ra.project.model.dto.response.user.UserResponse;
import ra.project.model.entity.User;
import ra.project.service.user.UserManageService;

import java.time.LocalDateTime;
import java.util.Collections;

@RestController
@RequestMapping("/api/users")
public class UserController {

    @Autowired
    private UserManageService userService;

    // API 7: Lấy danh sách tất cả users (phân trang)
    @GetMapping
    public ResponseEntity<APIResponse<UserResponse>> getAllUsers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        Pageable pageable = PageRequest.of(page, size);
        Page<UserResponse> userPage = userService.findAllUsers(pageable)
                .map(UserMapper::toResponse);

        Pagination pagination = new Pagination(
                userPage.getNumber(),
                userPage.getSize(),
                userPage.getTotalPages(),
                (int) userPage.getTotalElements()
        );

        DataResponse<UserResponse> dataResponse = new DataResponse<>(
                userPage.getContent(),
                pagination
        );

        APIResponse<UserResponse> response = new APIResponse<>(
                true,
                "Users retrieved successfully",
                dataResponse,
                Collections.emptyList(),
                LocalDateTime.now()
        );

        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    // API 8: Lấy thông tin chi tiết của một user
    @GetMapping("/{id}")
    public ResponseEntity<APIResponse<UserResponse>> getUserById(@PathVariable Integer id) {
        User user = userService.findUserById(id);

        UserResponse userResponse = UserMapper.toResponse(user);

        DataResponse<UserResponse> dataResponse = new DataResponse<>(
                Collections.singletonList(userResponse),
                null
        );

        APIResponse<UserResponse> response = new APIResponse<>(
                true,
                "User retrieved successfully",
                dataResponse,
                Collections.emptyList(),
                LocalDateTime.now()
        );

        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    // API 9: Cập nhật thông tin user (không đổi role, username, email)
    @PutMapping("/{id}")
    public ResponseEntity<APIResponse<UserResponse>> updateUser(
            @PathVariable Integer id,
            @RequestBody UserManagerUpdateRequest userUpdateRequest) {

        User userUpdate = User.builder()
                .fullname(userUpdateRequest.getFullname())
                .phone(userUpdateRequest.getPhone())
                .address(userUpdateRequest.getAddress())
                .status(userUpdateRequest.getStatus())
                .isDeleted(userUpdateRequest.getIsDeleted())
                .build();
            User updatedUser = userService.updateUser(id, userUpdate);

        UserResponse userResponse = UserMapper.toResponse(updatedUser);

        DataResponse<UserResponse> dataResponse = new DataResponse<>(
                Collections.singletonList(userResponse),
                null
        );

        APIResponse<UserResponse> response = new APIResponse<>(
                true,
                "User updated successfully",
                dataResponse,
                Collections.emptyList(),
                LocalDateTime.now()
        );

        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    // API 10: Cập nhật trạng thái user (body thay vì path)
    @PutMapping("/{id}/status")
    public ResponseEntity<APIResponse<UserResponse>> updateUserStatus(
            @PathVariable Integer id,
            @RequestBody UserStatusUpdateRequest statusRequest) {

        User updatedUser = userService.updateUserStatus(id, statusRequest.getStatus());

        UserResponse userResponse = UserMapper.toResponse(updatedUser);

        DataResponse<UserResponse> dataResponse = new DataResponse<>(
                Collections.singletonList(userResponse),
                null
        );

        APIResponse<UserResponse> response = new APIResponse<>(
                true,
                "User status updated successfully",
                dataResponse,
                Collections.emptyList(),
                LocalDateTime.now()
        );

        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    // API 11: Xóa tài khoản user (soft delete)
    @DeleteMapping("/{id}")
    public ResponseEntity<APIResponse<UserResponse>> softDeleteUser(@PathVariable Integer id) {
        userService.softDeleteUser(id);

        APIResponse<UserResponse> response = new APIResponse<>(
                true,
                "User deleted successfully",
                null,
                Collections.emptyList(),
                LocalDateTime.now()
        );

        return new ResponseEntity<>(response, HttpStatus.OK);
    }
}
