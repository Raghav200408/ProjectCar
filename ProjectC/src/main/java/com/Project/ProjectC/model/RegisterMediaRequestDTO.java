package com.Project.ProjectC.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

/** Sent after the browser upload. Size, length and format are read again from Cloudinary, not trusted from here. */
public record RegisterMediaRequestDTO(
        @NotNull @Positive Long checklistItemId,
        @NotBlank @Size(max = 255) String publicId) {}
