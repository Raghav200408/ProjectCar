package com.Project.ProjectC.model;

import jakarta.validation.constraints.*;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class ServiceRequestDTO {
    @NotBlank
    @Size(max = 150)
    private String name;

    private String description;
    @Size(max = 3000000)
    private String imageUrl;
    @Positive private Integer estimatedDurationMinutes;

    @Pattern(regexp = "active|inactive", message = "Status must be active or inactive")
    private String status;

    @NotNull @Positive private Long serviceCatalogId;

    @com.fasterxml.jackson.annotation.JsonAlias("isIndividuallyBookable")
    private Boolean individuallyBookable;

    @DecimalMin("0.00")
    @Digits(integer = 10, fraction = 2)
    private BigDecimal individualPrice;
}
