package com.Project.ProjectC.model;

import jakarta.validation.constraints.NotBlank;

public record GoogleLoginRequestDTO(@NotBlank String credential) {}
