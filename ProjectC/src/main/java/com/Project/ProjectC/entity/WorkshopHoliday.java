package com.Project.ProjectC.entity;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import lombok.Getter;
import lombok.Setter;

/** A day when the workshop is closed (public holiday). Nobody can book or reschedule onto it. */
@Entity
@Table(
        name = "workshop_holidays",
        uniqueConstraints = @UniqueConstraint(name = "workshop_holidays_date_unique", columnNames = "holiday_date"))
@Getter
@Setter
public class WorkshopHoliday {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "holiday_date", nullable = false)
    private LocalDate holidayDate;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(name = "created_at", nullable = false, updatable = false)
    private OffsetDateTime createdAt;

    @PrePersist
    void onCreate() {
        createdAt = OffsetDateTime.now();
    }
}
