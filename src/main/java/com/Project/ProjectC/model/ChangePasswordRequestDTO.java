package com.Project.ProjectC.model;
import jakarta.validation.constraints.*;
public record ChangePasswordRequestDTO(@NotBlank String currentPassword,@NotBlank @Size(min=8,max=72) String newPassword) {}
