package ra.project.service.user;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import ra.project.model.entity.User;
import ra.project.model.enums.DeletionStatus;
import ra.project.model.enums.UserStatus;
import ra.project.repository.UserRepository;

import java.time.LocalDate;


@Service
public class UserManageServiceImpl implements UserManageService{
    @Autowired
    private UserRepository userRepository;

    public Page<User> findAllUsers(Pageable pageable) {
        return userRepository.findAll(pageable);
    }

    public User findUserById(Integer id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found with id: " + id));
    }

    @Override
    public User updateUser(Integer id, User userUpdate) {
        User existingUser = findUserById(id);

        // Kiểm tra email trùng
        if (userUpdate.getEmail() != null &&
                userRepository.existsByEmail(userUpdate.getEmail()) &&
                !existingUser.getEmail().equals(userUpdate.getEmail())) {
            throw new RuntimeException("Email already exists");
        }

        if (userUpdate.getEmail() != null) existingUser.setEmail(userUpdate.getEmail());
        if (userUpdate.getFullname() != null) existingUser.setFullname(userUpdate.getFullname());
        if (userUpdate.getPhone() != null) existingUser.setPhone(userUpdate.getPhone());
        if (userUpdate.getAddress() != null) existingUser.setAddress(userUpdate.getAddress());
        if (userUpdate.getStatus() != null) existingUser.setStatus(userUpdate.getStatus());
        if (userUpdate.getIsLogin() != null) existingUser.setIsLogin(userUpdate.getIsLogin());
        if (userUpdate.getIsDeleted() != null) existingUser.setIsDeleted(userUpdate.getIsDeleted());

        // Nếu Manager được phép đổi roles
        if (userUpdate.getRoles() != null) {
            existingUser.setRoles(userUpdate.getRoles());
        }

        // Nếu Manager được phép đổi cartItems (hiếm gặp nhưng bạn đã có sẵn)
        if (userUpdate.getCartItems() != null) {
            existingUser.setCartItems(userUpdate.getCartItems());
        }
        existingUser.setUpdatedAt(LocalDate.now());

        return userRepository.save(existingUser);
    }


    public User updateUserStatus(Integer id, UserStatus status) {
        User existingUser = findUserById(id);
        existingUser.setStatus(status);
        return userRepository.save(existingUser);
    }

    public void softDeleteUser(Integer id) {
        User existingUser = findUserById(id);
        existingUser.setIsDeleted(DeletionStatus.DELETED);
        userRepository.save(existingUser);
    }
}
