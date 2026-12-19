package com.Project.ProjectC.entity;

import jakarta.persistence.*;

import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "users")
@Getter
@Setter
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "role_id", nullable = false)
    private Role role;

    @Column(name = "first_name", nullable = false, length = 100)
    private String firstName;

    @Column(name = "last_name", length = 100)
    private String lastName;

    @Column(nullable = false, length = 320)
    private String email;

    @Column(name = "google_subject", unique = true, length = 255)
    private String googleSubject;

    @Column(length = 20)
    private String phone;

    @com.fasterxml.jackson.annotation.JsonIgnore
    @Column(nullable = false, columnDefinition = "text")
    private String password;

    @Column(nullable = false, length = 20)
    private String status = "active";

    @Column(name = "created_at", nullable = false, updatable = false)
    private java.time.OffsetDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private java.time.OffsetDateTime updatedAt;

    @Column(name = "deleted_at")
    private java.time.OffsetDateTime deletedAt;

    @PrePersist
    void onCreate() {
        createdAt = updatedAt = java.time.OffsetDateTime.now();
    }

    @PreUpdate
    void onUpdate() {
        updatedAt = java.time.OffsetDateTime.now();
    }
}
