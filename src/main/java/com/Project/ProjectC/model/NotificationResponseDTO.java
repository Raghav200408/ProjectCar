package com.Project.ProjectC.model;

import com.Project.ProjectC.entity.Notification;
import java.time.OffsetDateTime;

public record NotificationResponseDTO(Long id, String type, String title, String message,
                                      Long bookingId, String bookingReference,
                                      OffsetDateTime createdAt, OffsetDateTime readAt) {
    public NotificationResponseDTO(Notification item) {
        this(item.getId(), item.getType(), item.getTitle(), item.getMessage(),
             item.getBooking() == null ? null : item.getBooking().getId(),
             item.getBooking() == null ? null : item.getBooking().getBookingReference(),
             item.getCreatedAt(), item.getReadAt());
    }
}
