package com.Project.ProjectC.model;

import jakarta.validation.constraints.NotNull;
import java.util.Map;

public record InvoiceUpdateRequestDTO(@NotNull Map<String, Object> document) {}
