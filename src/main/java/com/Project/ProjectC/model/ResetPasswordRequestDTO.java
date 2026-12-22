package com.Project.ProjectC.model;
import jakarta.validation.constraints.*;
public record ResetPasswordRequestDTO(@NotBlank String token,@NotBlank @Size(min=8,max=72) String newPassword) {}
