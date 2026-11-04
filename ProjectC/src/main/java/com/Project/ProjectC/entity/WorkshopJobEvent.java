package com.Project.ProjectC.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.time.OffsetDateTime;

@Entity @Table(name = "workshop_job_events") @Getter @Setter
public class WorkshopJobEvent {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "job_id", nullable = false) private WorkshopJob job;
    @Column(nullable = false, length = 40) private String type;
    @Column(length = 30) private String previousStage;
    @Column(length = 30) private String newStage;
    private Long actorUserId;
    @Column(length = 320) private String actorName;
    @Column(columnDefinition = "text") private String notes;
    @Column(nullable = false, updatable = false) private OffsetDateTime occurredAt;
    @PrePersist void onCreate() { if (occurredAt == null) occurredAt = OffsetDateTime.now(); }
}
