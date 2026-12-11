package com.Project.ProjectC.entity;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import lombok.Getter;
import lombok.Setter;

/** One technician on one day: present, absent or half day. No row means "not marked". */
@Entity
@Table(
        name = "technician_attendance",
        uniqueConstraints = @UniqueConstraint(
                name = "technician_attendance_tech_date_unique",
                columnNames = {"technician_profile_id", "attendance_date"}),
        indexes = @Index(name = "technician_attendance_date", columnList = "attendance_date"))
@Getter
@Setter
public class TechnicianAttendance {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "technician_profile_id", nullable = false)
    private TechnicianProfile technicianProfile;

    @Column(name = "attendance_date", nullable = false)
    private LocalDate attendanceDate;

    /** present, absent or half_day. */
    @Column(nullable = false, length = 10)
    private String status;

    /** For half_day only: the half the technician is OFF. first_half = morning off, second_half = afternoon off. */
    @Column(name = "half", length = 12)
    private String half;

    @Column(length = 200)
    private String note;

    @Column(name = "marked_by_user_id", nullable = false)
    private Long markedByUserId;

    @Column(name = "marked_at", nullable = false)
    private OffsetDateTime markedAt;
}
