package com.Project.ProjectC.entity;

import jakarta.persistence.*;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

@Entity
@Table(
        name = "booking_inspection_results",
        uniqueConstraints =
                @UniqueConstraint(
                        name = "booking_inspection_results_inspection_item_unique",
                        columnNames = {"booking_inspection_id", "checklist_item_id"}))
@Getter
@Setter
public class BookingInspectionResult {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "booking_inspection_id", nullable = false)
    private BookingInspection bookingInspection;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "checklist_item_id", nullable = false)
    private InspectionChecklistItem checklistItem;

    @Column(nullable = false, length = 30)
    private String result = "not_checked";

    @Column(name = "technician_notes", columnDefinition = "text")
    private String technicianNotes;

    @Column(name = "measurement_value", precision = 12, scale = 3)
    private BigDecimal measurementValue;

    @Column(name = "measurement_unit", length = 30)
    private String measurementUnit;

    @Column(name = "checked_at")
    private OffsetDateTime checkedAt;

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
