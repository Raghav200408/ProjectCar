package com.Project.ProjectC.model;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record MediaUploadSignatureRequestDTO(@NotNull @Positive Long checklistItemId) {}
