package com.Project.ProjectC.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

@Entity
@Table(name = "booking_parts")
@Getter
@Setter
public class BookingPart {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "booking_id", nullable = false)
    private Booking booking;

    @Column(name = "name", nullable = false, length = 150)
    private String name;

    @Min(1)
    @Column(name = "quantity", nullable = false)
    private Integer quantity = 1;

    @DecimalMin("0.00")
    @Column(name = "unit_price", nullable = false, precision = 12, scale = 2)
    private BigDecimal unitPrice;

    @Column(name = "customer_approval", length = 20)
    private String customerApproval = "pending";

    @Column(name = "status", nullable = false, length = 20)
    private String status = "requested";

    @Column(name = "work_status", nullable = false, length = 20, columnDefinition = "varchar(20) default 'pending'")
    private String workStatus = "pending";

    @Column(name = "technician_notes", columnDefinition = "text")
    private String technicianNotes;

    @Column(name = "image_base64", columnDefinition = "text")
    private String imageBase64;

    @Column(name = "created_at", nullable = false, updatable = false)
    private OffsetDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private OffsetDateTime updatedAt;

    @PrePersist
    void onCreate() {
        createdAt = updatedAt = OffsetDateTime.now();
    }

    @PreUpdate
    void onUpdate() {
        updatedAt = OffsetDateTime.now();
    }
}
