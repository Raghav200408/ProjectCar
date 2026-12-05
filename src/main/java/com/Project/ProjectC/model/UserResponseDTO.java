package com.Project.ProjectC.model;

import com.Project.ProjectC.entity.ManagerProfile;
import com.Project.ProjectC.entity.TechnicianProfile;
import com.Project.ProjectC.entity.User;
import com.fasterxml.jackson.annotation.JsonInclude;

import lombok.Getter;

import java.time.LocalDate;

@Getter
public class UserResponseDTO {
    private final Long id;
    private final String firstName, lastName, email, phone, role, status;

    @JsonInclude(JsonInclude.Include.NON_NULL)
    private Long profileId;

    @JsonInclude(JsonInclude.Include.NON_NULL)
    private String employeeCode;

    @JsonInclude(JsonInclude.Include.NON_NULL)
    private LocalDate joiningDate;

    @JsonInclude(JsonInclude.Include.NON_NULL)
    private String designation;

    @JsonInclude(JsonInclude.Include.NON_NULL)
    private String department;

    @JsonInclude(JsonInclude.Include.NON_NULL)
    private String specialization;

    @JsonInclude(JsonInclude.Include.NON_NULL)
    private Short experienceYears;

    @JsonInclude(JsonInclude.Include.NON_NULL)
    private String availabilityStatus;

    public UserResponseDTO(User user) {
        id = user.getId();
        firstName = user.getFirstName();
        lastName = user.getLastName();
        email = user.getEmail();
        phone = user.getPhone();
        role = user.getRole().getName();
        status = user.getStatus();
    }

    public UserResponseDTO(User user, ManagerProfile profile) {
        this(user);
        profileId = profile.getId();
        employeeCode = profile.getEmployeeCode();
        joiningDate = profile.getJoiningDate();
        designation = profile.getDesignation();
        department = profile.getDepartment();
    }

    public UserResponseDTO(User user, TechnicianProfile profile) {
        this(user);
        profileId = profile.getId();
        employeeCode = profile.getEmployeeCode();
        joiningDate = profile.getJoiningDate();
        specialization = profile.getSpecialization();
        experienceYears = profile.getExperienceYears();
        availabilityStatus = profile.getAvailabilityStatus();
    }
}
