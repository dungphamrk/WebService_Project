package ra.project.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ra.project.model.entity.VerificationToken;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface VerificationTokenRepository extends JpaRepository<VerificationToken, Integer> {
    Optional<VerificationToken> findByEmail(String email);
    List<VerificationToken> findByExpiryTimeBefore(LocalDateTime time);
    void deleteByEmail(String email);
}
