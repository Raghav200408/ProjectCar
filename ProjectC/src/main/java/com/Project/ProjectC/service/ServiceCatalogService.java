package com.Project.ProjectC.service;

import com.Project.ProjectC.entity.ServiceCatalog;
import com.Project.ProjectC.entity.ServiceItem;
import com.Project.ProjectC.model.*;
import com.Project.ProjectC.repository.ServiceCatalogRepository;
import com.Project.ProjectC.repository.ServiceItemRepository;

import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.time.OffsetDateTime;

@Service
@RequiredArgsConstructor
public class ServiceCatalogService {
    private final ServiceCatalogRepository catalogs;
    private final ServiceItemRepository services;

    @Transactional
    public ServiceCatalogResponseDTO createCatalog(ServiceCatalogRequestDTO request) {
        String name = request.getName().trim();
        if (catalogs.existsByNameIgnoreCaseAndDeletedAtIsNull(name))
            throw conflict("Catalog name already exists.");
        ServiceCatalog catalog = new ServiceCatalog();
        applyCatalog(catalog, request);
        return new ServiceCatalogResponseDTO(catalogs.saveAndFlush(catalog));
    }

    @Transactional(readOnly = true)
    public Page<ServiceCatalogResponseDTO> listCatalogs(String status, int page, int size) {
        return catalogs.search(status, pageable(page, size)).map(ServiceCatalogResponseDTO::new);
    }

    @Transactional(readOnly = true)
    public ServiceCatalogResponseDTO getCatalog(Long id) {
        return new ServiceCatalogResponseDTO(catalog(id));
    }
    @Transactional(readOnly = true)
    public Page<ServiceCatalogResponseDTO> listCatalogsForManagement(int page, int size) {
        return catalogs.findAllForManagement(pageable(page, size)).map(ServiceCatalogResponseDTO::new);
    }

    @Transactional
    public ServiceCatalogResponseDTO updateCatalog(Long id, ServiceCatalogRequestDTO request) {
        ServiceCatalog catalog =
                catalogs.findForUpdate(id).orElseThrow(() -> notFound("Catalog not found."));
        if (catalogs.existsByNameIgnoreCaseAndDeletedAtIsNullAndIdNot(
                request.getName().trim(), id)) {
            throw conflict("Catalog name already exists.");
        }
        applyCatalog(catalog, request);
        return new ServiceCatalogResponseDTO(catalogs.saveAndFlush(catalog));
    }

    @Transactional
    public ServiceResponseDTO createService(ServiceRequestDTO request) {
        ServiceCatalog catalog = catalog(request.getServiceCatalogId());
        if (services.existsByServiceCatalog_IdAndNameIgnoreCaseAndDeletedAtIsNull(
                catalog.getId(), request.getName().trim())) {
            throw conflict("Service name already exists in this catalog.");
        }
        ServiceItem service = new ServiceItem();
        service.setServiceCatalog(catalog);
        applyService(service, request);
        return new ServiceResponseDTO(services.saveAndFlush(service));
    }

    @Transactional(readOnly = true)
    public Page<ServiceResponseDTO> listServices(
            Long catalogId, String status, Boolean bookable, int page, int size) {
        if (catalogId != null) catalog(catalogId);
        return services.search(catalogId, status, bookable, pageable(page, size))
                .map(ServiceResponseDTO::new);
    }

    @Transactional(readOnly = true)
    public ServiceResponseDTO getService(Long id) {
        ServiceItem service =
                services.findByIdAndDeletedAtIsNull(id)
                        .orElseThrow(() -> notFound("Service not found."));
        if (service.getServiceCatalog().getDeletedAt() != null)
            throw notFound("Service not found.");
        return new ServiceResponseDTO(service);
    }
    @Transactional(readOnly = true)
    public Page<ServiceResponseDTO> listServicesForManagement(int page, int size) {
        return services.findAllForManagement(pageable(page, size)).map(ServiceResponseDTO::new);
    }

    @Transactional
    public ServiceResponseDTO updateService(Long id, ServiceRequestDTO request) {
        ServiceItem service =
                services.findForUpdate(id).orElseThrow(() -> notFound("Service not found."));
        if (service.getServiceCatalog().getDeletedAt() != null)
            throw notFound("Catalog not found.");
        if (!service.getServiceCatalog().getId().equals(request.getServiceCatalogId())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Service catalog cannot be changed through this API.");
        }
        if (services.existsByServiceCatalog_IdAndNameIgnoreCaseAndDeletedAtIsNullAndIdNot(
                request.getServiceCatalogId(), request.getName().trim(), id)) {
            throw conflict("Service name already exists in this catalog.");
        }
        applyService(service, request);
        return new ServiceResponseDTO(services.saveAndFlush(service));
    }

    @Transactional
    public void deleteCatalog(Long id) {
        ServiceCatalog catalog = catalogs.findForUpdate(id).orElseThrow(() -> notFound("Catalog not found."));
        catalog.setStatus("inactive");
        catalog.setDeletedAt(OffsetDateTime.now());
        catalogs.saveAndFlush(catalog);
        services.softDeleteByCatalogId(id, OffsetDateTime.now());
    }

    @Transactional
    public void deleteService(Long id) {
        ServiceItem item = services.findForUpdate(id).orElseThrow(() -> notFound("Service not found."));
        item.setStatus("inactive");
        item.setDeletedAt(OffsetDateTime.now());
        services.saveAndFlush(item);
    }
    @Transactional
    public ServiceResponseDTO restoreService(Long id) {
        ServiceItem item = services.findForRestore(id).orElseThrow(() -> notFound("Service not found."));
        if (item.getDeletedAt() == null && "active".equals(item.getStatus())) return new ServiceResponseDTO(item);
        if (item.getServiceCatalog().getDeletedAt() != null || !"active".equals(item.getServiceCatalog().getStatus()))
            throw conflict("Activate the service package before activating this service.");
        if (services.existsByServiceCatalog_IdAndNameIgnoreCaseAndDeletedAtIsNullAndIdNot(item.getServiceCatalog().getId(), item.getName(), item.getId()))
            throw conflict("An active service with this name already exists in the package.");
        item.setDeletedAt(null);
        item.setStatus("active");
        return new ServiceResponseDTO(services.saveAndFlush(item));
    }

    private void applyCatalog(ServiceCatalog catalog, ServiceCatalogRequestDTO request) {
        catalog.setName(request.getName().trim());
        catalog.setDescription(clean(request.getDescription()));
        catalog.setImageUrl(clean(request.getImageUrl()));
        catalog.setPackagePrice(request.getPackagePrice());
        catalog.setEstimatedDurationMinutes(request.getEstimatedDurationMinutes());
        if (request.getCurrency() != null) catalog.setCurrency(request.getCurrency());
        if (request.getStatus() != null) catalog.setStatus(request.getStatus());
    }

    private void applyService(ServiceItem service, ServiceRequestDTO request) {
        boolean bookable =
                request.getIndividuallyBookable() == null
                        ? service.isIndividuallyBookable()
                        : request.getIndividuallyBookable();
        if (bookable && request.getIndividualPrice() == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Individual price is required for an individually bookable service.");
        }
        service.setName(request.getName().trim());
        service.setDescription(clean(request.getDescription()));
        service.setImageUrl(clean(request.getImageUrl()));
        service.setEstimatedDurationMinutes(request.getEstimatedDurationMinutes());
        service.setIndividuallyBookable(bookable);
        service.setIndividualPrice(request.getIndividualPrice());
        if (request.getStatus() != null) service.setStatus(request.getStatus());
    }

    private ServiceCatalog catalog(Long id) {
        return catalogs.findByIdAndDeletedAtIsNull(id)
                .orElseThrow(() -> notFound("Catalog not found."));
    }

    private Pageable pageable(int page, int size) {
        return PageRequest.of(page, size, Sort.by("id").ascending());
    }

    private String clean(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }

    private ResponseStatusException notFound(String message) {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, message);
    }

    private ResponseStatusException conflict(String message) {
        return new ResponseStatusException(HttpStatus.CONFLICT, message);
    }
}
