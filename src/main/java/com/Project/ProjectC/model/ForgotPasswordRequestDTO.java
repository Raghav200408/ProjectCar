package com.Project.ProjectC.model;
import jakarta.validation.constraints.*;
public record ForgotPasswordRequestDTO(@NotBlank @Email String email) {}
