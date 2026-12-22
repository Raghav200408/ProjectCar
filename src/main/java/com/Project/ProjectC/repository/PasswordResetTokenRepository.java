package com.Project.ProjectC.repository;
import com.Project.ProjectC.entity.PasswordResetToken;
import java.time.OffsetDateTime;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import jakarta.persistence.LockModeType;
public interface PasswordResetTokenRepository extends JpaRepository<PasswordResetToken,Long> {
 @Lock(LockModeType.PESSIMISTIC_WRITE) Optional<PasswordResetToken> findByTokenHash(String hash);
 void deleteByUser_Id(Long id);
 boolean existsByUser_IdAndCreatedAtAfter(Long id,OffsetDateTime since);
}
