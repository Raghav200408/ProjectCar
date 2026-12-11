package com.Project.ProjectC.model;

import com.Project.ProjectC.entity.ServiceCatalog;

import lombok.Getter;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

@Getter
public class ServiceCatalogResponseDTO {
    private final Long id;
    private final String name, description, currency, status, imageUrl;
    private final BigDecimal packagePrice;
    private final Integer estimatedDurationMinutes;
    private final OffsetDateTime createdAt, updatedAt;

    public ServiceCatalogResponseDTO(ServiceCatalog catalog) {
        id = catalog.getId();
        name = catalog.getName();
        description = catalog.getDescription();
        imageUrl = catalog.getImageUrl();
        currency = catalog.getCurrency();
        status = catalog.getStatus();
        packagePrice = catalog.getPackagePrice();
        estimatedDurationMinutes = catalog.getEstimatedDurationMinutes();
        createdAt = catalog.getCreatedAt();
        updatedAt = catalog.getUpdatedAt();
    }
}
