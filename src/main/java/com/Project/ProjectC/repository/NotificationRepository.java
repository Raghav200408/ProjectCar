package com.Project.ProjectC.repository;

import com.Project.ProjectC.entity.Notification;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface NotificationRepository extends JpaRepository<Notification, Long> {
    List<Notification> findTop30ByRecipient_IdOrderByCreatedAtDesc(Long userId);
    long countByRecipient_IdAndReadAtIsNull(Long userId);
    Optional<Notification> findByIdAndRecipient_Id(Long id, Long userId);
    List<Notification> findByRecipient_IdAndReadAtIsNull(Long userId);
}
