package com.Project.ProjectC.model;

import com.Project.ProjectC.entity.ServiceItem;

import lombok.Getter;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

@Getter
public class ServiceResponseDTO {
    private final Long id, serviceCatalogId;
    private final String name, description, status, currency, catalogStatus, imageUrl;
    private final Integer estimatedDurationMinutes;
    private final boolean individuallyBookable;
    private final BigDecimal individualPrice;
    private final OffsetDateTime createdAt, updatedAt;

    public ServiceResponseDTO(ServiceItem service) {
        id = service.getId();
        serviceCatalogId = service.getServiceCatalog().getId();
        name = service.getName();
        description = service.getDescription();
        imageUrl = service.getImageUrl();
        status = service.getStatus();
        currency = service.getServiceCatalog().getCurrency();
        catalogStatus = service.getServiceCatalog().getStatus();
        estimatedDurationMinutes = service.getEstimatedDurationMinutes();
        individuallyBookable = service.isIndividuallyBookable();
        individualPrice = service.getIndividualPrice();
        createdAt = service.getCreatedAt();
        updatedAt = service.getUpdatedAt();
    }
}
