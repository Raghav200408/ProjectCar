package com.Project.ProjectC.model;

import jakarta.validation.constraints.*;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class StaffRegisterRequestDTO extends RegisterRequestDTO {
    @NotBlank
    @Size(max = 50)
    private String employeeCode;

    @PastOrPresent private java.time.LocalDate joiningDate;
}
