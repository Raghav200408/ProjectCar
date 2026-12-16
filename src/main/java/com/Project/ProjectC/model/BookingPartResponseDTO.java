package com.Project.ProjectC.model;

import com.Project.ProjectC.entity.BookingPart;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

public record BookingPartResponseDTO(
        Long id,
        Long bookingId,
        String name,
        Integer quantity,
        BigDecimal unitPrice,
        String customerApproval,
        String status,
        String workStatus,
        String technicianNotes,
        String imageBase64,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt) {

    public BookingPartResponseDTO(BookingPart part) {
        this(
                part.getId(),
                part.getBooking().getId(),
                part.getName(),
                part.getQuantity(),
                part.getUnitPrice(),
                part.getCustomerApproval() == null ? "approved" : part.getCustomerApproval(),
                part.getStatus(),
                part.getWorkStatus(),
                part.getTechnicianNotes(),
                part.getImageBase64(),
                part.getCreatedAt(),
                part.getUpdatedAt());
    }
}
