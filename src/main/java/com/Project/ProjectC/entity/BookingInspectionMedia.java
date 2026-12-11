package com.Project.ProjectC.entity;

import jakarta.persistence.*;
import java.time.OffsetDateTime;
import lombok.Getter;
import lombok.Setter;

/**
 * A video (later also photos) attached to one checklist item of a booking. The file is in Cloudinary;
 * this row keeps only the reference. It links to booking + checklist item because the inspection row
 * is created only when the technician submits the checklist.
 */
@Entity
@Table(
        name = "booking_inspection_media",
        indexes = @Index(name = "booking_inspection_media_booking_item", columnList = "booking_id, checklist_item_id"))
@Getter
@Setter
public class BookingInspectionMedia {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "booking_id", nullable = false)
    private Booking booking;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "checklist_item_id", nullable = false)
    private InspectionChecklistItem checklistItem;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "technician_profile_id", nullable = false)
    private TechnicianProfile technicianProfile;

    /** "video" for now. */
    @Column(nullable = false, length = 10)
    private String kind = "video";

    @Column(name = "public_id", nullable = false, unique = true, length = 255)
    private String publicId;

    @Column(name = "resource_version", nullable = false, length = 30)
    private String resourceVersion;

    @Column(length = 20)
    private String format;

    @Column(name = "size_bytes", nullable = false)
    private Long sizeBytes;

    @Column(name = "duration_seconds")
    private Double durationSeconds;

    @Column(name = "created_at", nullable = false, updatable = false)
    private OffsetDateTime createdAt;

    /** Set when someone deletes the clip. The row stays so the cleanup job can retry the Cloudinary delete. */
    @Column(name = "deleted_at")
    private OffsetDateTime deletedAt;

    /** Set when Cloudinary confirmed the delete. */
    @Column(name = "destroyed_at")
    private OffsetDateTime destroyedAt;

    @PrePersist
    void onCreate() {
        createdAt = OffsetDateTime.now();
    }
}
