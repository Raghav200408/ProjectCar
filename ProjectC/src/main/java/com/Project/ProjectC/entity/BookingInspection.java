package com.Project.ProjectC.entity;

import jakarta.persistence.*;

import lombok.Getter;
import lombok.Setter;

import java.time.OffsetDateTime;

@Entity
@Table(
        name = "booking_inspections",
        uniqueConstraints = @UniqueConstraint(
                name = "booking_inspections_booking_item_technician_unique",
                columnNames = {"booking_id", "checklist_item_id", "technician_profile_id"}))
@Getter
@Setter
public class BookingInspection {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "booking_id", nullable = false)
    private Booking booking;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "checklist_id", nullable = false)
    private InspectionChecklist checklist;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "checklist_item_id")
    private InspectionChecklistItem checklistItem;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "technician_profile_id", nullable = false)
    private TechnicianProfile technicianProfile;

    @Column(nullable = false, length = 20)
    private String status = "pending";

    @Column(name = "overall_notes", columnDefinition = "text")
    private String overallNotes;

    @Column(name = "image_base64", columnDefinition = "text")
    private String imageBase64;

    @Column(nullable = false, length = 30, columnDefinition = "varchar(30) default 'not_checked'")
    private String result = "not_checked";

    @Column(name = "technician_notes", columnDefinition = "text")
    private String technicianNotes;

    @Column(name = "started_at")
    private OffsetDateTime startedAt;

    @Column(name = "completed_at")
    private OffsetDateTime completedAt;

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
