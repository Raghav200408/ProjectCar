package com.Project.ProjectC.model;

import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;

public record MarkAllPresentRequestDTO(@NotNull LocalDate date) {}
