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
        String status,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt) {

    public BookingPartResponseDTO(BookingPart part) {
        this(
                part.getId(),
                part.getBooking().getId(),
                part.getName(),
                part.getQuantity(),
                part.getUnitPrice(),
                part.getStatus(),
                part.getCreatedAt(),
                part.getUpdatedAt());
    }
}
