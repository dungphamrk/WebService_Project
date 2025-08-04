package ra.project.service.user;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import ra.project.model.entity.User;
import ra.project.model.enums.DeletionStatus;
import ra.project.model.enums.UserStatus;
import ra.project.repository.UserRepository;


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

    public User updateUser(Integer id, User userUpdate) {
        User existingUser = findUserById(id);
        if (userRepository.existsByUsername(userUpdate.getUsername()) &&
                !existingUser.getUsername().equals(userUpdate.getUsername())) {
            throw new RuntimeException("Username already exists");
        }
        if (userRepository.existsByEmail(userUpdate.getEmail()) &&
                !existingUser.getEmail().equals(userUpdate.getEmail())) {
            throw new RuntimeException("Email already exists");
        }
        existingUser.setUsername(userUpdate.getUsername());
        existingUser.setEmail(userUpdate.getEmail());
        existingUser.setFullname(userUpdate.getFullname());
        // Không cập nhật role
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
