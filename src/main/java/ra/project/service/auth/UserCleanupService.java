package ra.project.service.auth;

import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import ra.project.model.entity.User;
import ra.project.model.entity.VerificationToken;
import ra.project.model.enums.VerificationStatus;
import ra.project.repository.UserRepository;
import ra.project.repository.VerificationTokenRepository;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class UserCleanupService {
    private final VerificationTokenRepository tokenRepository;
    private final UserRepository userRepository;

    @Autowired
    public UserCleanupService(VerificationTokenRepository tokenRepository, UserRepository userRepository) {
        this.tokenRepository = tokenRepository;
        this.userRepository = userRepository;
    }

    @Scheduled(fixedRate = 60000)
    @Transactional
    public void deleteUsersWithExpiredTokens() {
        LocalDateTime now = LocalDateTime.now();

        // Lấy tất cả token đã hết hạn
        List<VerificationToken> expiredTokens = tokenRepository.findByExpiryTimeBefore(now);

        for (VerificationToken token : expiredTokens) {
            // Tìm user theo email token
            User user = userRepository.findByEmail(token.getEmail()).orElseThrow(()->new RuntimeException("User not found"));
            if (user != null && user.getIsVerify() == VerificationStatus.NOT_VERIFIED) {
                userRepository.delete(user);     // Xóa user
                tokenRepository.delete(token);   // Xóa token
                System.out.println("Deleted unverified user: " + user.getEmail());
            } else {
                // Nếu user đã verify thì chỉ cần xóa token
                tokenRepository.delete(token);
            }
        }
    }
}
