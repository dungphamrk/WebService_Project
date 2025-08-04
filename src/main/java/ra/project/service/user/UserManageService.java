package ra.project.service.user;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import ra.project.model.entity.User;
import ra.project.model.enums.UserStatus;

public interface UserManageService {
    Page<User> findAllUsers(Pageable pageable);
    User findUserById(Integer id);
    public User updateUser(Integer id, User userUpdate);
    public User updateUserStatus(Integer id, UserStatus status);
    public void softDeleteUser(Integer id);
}
