package com.Project.ProjectC.service;

import com.Project.ProjectC.entity.Booking;
import com.Project.ProjectC.entity.Notification;
import com.Project.ProjectC.entity.User;
import com.Project.ProjectC.model.NotificationResponseDTO;
import com.Project.ProjectC.repository.NotificationRepository;
import com.Project.ProjectC.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.time.OffsetDateTime;
import java.util.List;

@Service @RequiredArgsConstructor
public class NotificationService {
    private final NotificationRepository notifications;
    private final UserRepository users;

    public void notifyUser(User recipient, Booking booking, String type, String title, String message) {
        if (recipient == null || recipient.getDeletedAt() != null || !"active".equals(recipient.getStatus())) return;
        Notification item = new Notification();
        item.setRecipient(recipient);
        item.setBooking(booking);
        item.setType(type);
        item.setTitle(title);
        item.setMessage(message);
        notifications.save(item);
    }

    public void notifyManagers(Booking booking, String type, String title, String message) {
        users.findByRole_NameAndStatusAndDeletedAtIsNull("manager", "active")
                .forEach(user -> notifyUser(user, booking, type, title, message));
    }

    @Transactional(readOnly = true)
    public List<NotificationResponseDTO> list(Long userId) {
        return notifications.findTop30ByRecipient_IdOrderByCreatedAtDesc(userId).stream()
                .map(NotificationResponseDTO::new).toList();
    }

    @Transactional(readOnly = true)
    public long unreadCount(Long userId) { return notifications.countByRecipient_IdAndReadAtIsNull(userId); }

    @Transactional
    public void markRead(Long id, Long userId) {
        Notification item = notifications.findByIdAndRecipient_Id(id, userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Notification not found."));
        if (item.getReadAt() == null) item.setReadAt(OffsetDateTime.now());
    }

    @Transactional
    public void markAllRead(Long userId) {
        OffsetDateTime now = OffsetDateTime.now();
        notifications.findByRecipient_IdAndReadAtIsNull(userId).forEach(item -> item.setReadAt(now));
    }
}
