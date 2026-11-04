package com.Project.ProjectC.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.time.OffsetDateTime;

@Entity
@Table(name = "workshop_jobs")
@Getter
@Setter
public class WorkshopJob {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, unique = true, length = 40)
    private String reference;
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "booking_id", nullable = false, unique = true)
    private Booking booking;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "technician_profile_id")
    private TechnicianProfile technicianProfile;
    @Column(nullable = false, length = 30)
    private String stage = "assigned";
    @Column(nullable = false, length = 20)
    private String status = "active";
    private OffsetDateTime checkedInAt;
    @Column(nullable = false)
    private OffsetDateTime stageEnteredAt;
    private OffsetDateTime promisedAt;
    @Column(columnDefinition = "text")
    private String notes;
    private OffsetDateTime deliveredAt;
    private OffsetDateTime cancelledAt;
    @Version private Long version;
    @Column(nullable = false, updatable = false)
    private OffsetDateTime createdAt;
    @Column(nullable = false)
    private OffsetDateTime updatedAt;

    @PrePersist void onCreate() {
        createdAt = updatedAt = OffsetDateTime.now();
        if (stageEnteredAt == null) stageEnteredAt = createdAt;
    }
    @PreUpdate void onUpdate() { updatedAt = OffsetDateTime.now(); }
}
