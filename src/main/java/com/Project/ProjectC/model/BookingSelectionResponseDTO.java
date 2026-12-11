package com.Project.ProjectC.model;

import com.Project.ProjectC.entity.BookingServiceSelection;
import java.math.BigDecimal;

public record BookingSelectionResponseDTO(
        Long id,
        Long serviceCatalogId,
        Long serviceId,
        String name,
        BigDecimal price) {
    public BookingSelectionResponseDTO(BookingServiceSelection selection) {
        this(
                selection.getId(),
                selection.getServiceCatalog() == null
                        ? null : selection.getServiceCatalog().getId(),
                selection.getServiceItem() == null
                        ? null : selection.getServiceItem().getId(),
                selection.getName(),
                selection.getPrice());
    }
}
