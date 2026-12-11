package com.Project.ProjectC.entity;

import jakarta.persistence.*;

import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "technician_profiles")
@Getter
@Setter
public class TechnicianProfile {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;

    @Column(name = "employee_code", nullable = false, unique = true, length = 50)
    private String employeeCode;

    @Column(name = "joining_date")
    private java.time.LocalDate joiningDate;

    @Column(length = 150)
    private String specialization;

    @Column(name = "experience_years")
    private Short experienceYears;

    @Column(name = "availability_status", nullable = false, length = 20)
    private String availabilityStatus = "available";
}
