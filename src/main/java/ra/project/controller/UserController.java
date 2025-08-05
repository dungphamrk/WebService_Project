package ra.project.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import ra.project.model.dto.response.APIResponse;
import ra.project.model.dto.response.DataResponse;
import ra.project.model.dto.response.Pagination;
import ra.project.model.entity.User;
import ra.project.model.enums.UserStatus;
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
    public ResponseEntity<APIResponse<User>> getAllUsers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        Pageable pageable = PageRequest.of(page, size);
        Page<User> userPage = userService.findAllUsers(pageable);

        Pagination pagination = new Pagination(
                userPage.getNumber(),
                userPage.getSize(),
                userPage.getTotalPages(),
                (int) userPage.getTotalElements()
        );

        DataResponse<User> dataResponse = new DataResponse<>(
                userPage.getContent(),
                pagination
        );

        APIResponse<User> response = new APIResponse<>(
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
    public ResponseEntity<APIResponse<User>> getUserById(@PathVariable Integer id) {
        User user = userService.findUserById(id);

        DataResponse<User> dataResponse = new DataResponse<>(
                Collections.singletonList(user),
                null
        );

        APIResponse<User> response = new APIResponse<>(
                true,
                "User retrieved successfully",
                dataResponse,
                Collections.emptyList(),
                LocalDateTime.now()
        );

        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    // API 9: Cập nhật thông tin user (không đổi role)
    @PutMapping("/{id}")
    public ResponseEntity<APIResponse<User>> updateUser(
            @PathVariable Integer id,
            @RequestBody User userUpdate) {

        User updatedUser = userService.updateUser(id, userUpdate);

        DataResponse<User> dataResponse = new DataResponse<>(
                Collections.singletonList(updatedUser),
                null
        );

        APIResponse<User> response = new APIResponse<>(
                true,
                "User updated successfully",
                dataResponse,
                Collections.emptyList(),
                LocalDateTime.now()
        );

        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    // API 10: Cập nhật trạng thái user
    @PutMapping("/{id}/{status}")
    public ResponseEntity<APIResponse<User>> updateUserStatus(
            @PathVariable Integer id,
            @PathVariable UserStatus status) {

        User updatedUser = userService.updateUserStatus(id, status);

        DataResponse<User> dataResponse = new DataResponse<>(
                Collections.singletonList(updatedUser),
                null
        );

        APIResponse<User> response = new APIResponse<>(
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
    public ResponseEntity<APIResponse<User>> softDeleteUser(@PathVariable Integer id) {
        userService.softDeleteUser(id);

        APIResponse<User> response = new APIResponse<>(
                true,
                "User deleted successfully",
                null,
                Collections.emptyList(),
                LocalDateTime.now()
        );

        return new ResponseEntity<>(response, HttpStatus.OK);
    }
}
