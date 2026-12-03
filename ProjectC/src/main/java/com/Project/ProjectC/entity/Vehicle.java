package com.Project.ProjectC.entity;

import jakarta.persistence.*;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.time.OffsetDateTime;

@Entity
@Table(name = "vehicles")
@Getter
@Setter
public class Vehicle {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id", nullable = false)
    private User customer;

    @Column(name = "registration_number", length = 30)
    private String registrationNumber;

    @Column(name = "registration_region", length = 50)
    private String registrationRegion;

    @Column(nullable = false, length = 100)
    private String make;

    @Column(nullable = false, length = 100)
    private String model;

    @Column(name = "manufacturing_year", nullable = false)
    private Short manufacturingYear;

    @Column(length = 100)
    private String series;

    @Column(length = 100)
    private String variant;

    @Column(length = 50)
    private String colour;

    @Column(name = "image_base64", columnDefinition = "text")
    private String imageBase64;

    @Column(nullable = false, length = 20)
    private String status = "active";

    @Column(name = "vin", length = 50)
    private String vin;

    @Column(name = "build_date")
    private LocalDate buildDate;

    @Column(name = "engine", length = 150)
    private String engine;

    @Column(name = "cylinders")
    private Integer cylinders;

    @Column(name = "capacity_cc")
    private Integer capacityCC;

    @Column(name = "fuel", length = 50)
    private String fuel;

    @Column(name = "transmission", length = 100)
    private String transmission;

    @Column(name = "drive_type", length = 100)
    private String driveType;

    @Column(name = "body", length = 100)
    private String body;

    @Column(name = "front_ride_height_rh_mm")
    private Integer frontRideHeightRhMm;

    @Column(name = "front_ride_height_lh_mm")
    private Integer frontRideHeightLhMm;

    @Column(name = "rear_ride_height_rh_mm")
    private Integer rearRideHeightRhMm;

    @Column(name = "rear_ride_height_lh_mm")
    private Integer rearRideHeightLhMm;

    @Column(name = "front_tyre_width")
    private Integer frontTyreWidth;

    @Column(name = "front_tyre_profile")
    private Integer frontTyreProfile;

    @Column(name = "front_rim_size", length = 30)
    private String frontRimSize;

    @Column(name = "front_tyre_load_rating")
    private Integer frontTyreLoadRating;

    @Column(name = "rear_tyre_width")
    private Integer rearTyreWidth;

    @Column(name = "rear_tyre_profile")
    private Integer rearTyreProfile;

    @Column(name = "rear_rim_size", length = 30)
    private String rearRimSize;

    @Column(name = "rear_tyre_load_rating")
    private Integer rearTyreLoadRating;

    @Column(name = "description", columnDefinition = "text")
    private String description;

    @Column(name = "created_at", nullable = false, updatable = false)
    private OffsetDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private OffsetDateTime updatedAt;

    @Column(name = "deleted_at")
    private OffsetDateTime deletedAt;

    @PrePersist
    void onCreate() {
        createdAt = updatedAt = OffsetDateTime.now();
    }

    @PreUpdate
    void onUpdate() {
        updatedAt = OffsetDateTime.now();
    }
}
