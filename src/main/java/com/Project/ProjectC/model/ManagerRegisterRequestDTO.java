package com.Project.ProjectC.model;

import jakarta.validation.constraints.*;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ManagerRegisterRequestDTO extends StaffRegisterRequestDTO {
    @Size(max = 100)
    private String designation;

    @Size(max = 100)
    private String department;
}
