package com.Project.ProjectC.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import com.Project.ProjectC.entity.*;
import com.Project.ProjectC.model.*;
import com.Project.ProjectC.repository.*;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.*;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

@ExtendWith(MockitoExtension.class)
class ServiceCatalogServiceTest {
    @Mock ServiceCatalogRepository catalogs;
    @Mock ServiceItemRepository services;
    @InjectMocks ServiceCatalogService service;

    private ServiceCatalog catalog() {
        ServiceCatalog catalog = new ServiceCatalog();
        catalog.setId(1L);
        catalog.setName("Basic Service");
        return catalog;
    }

    private ServiceCatalogRequestDTO catalogRequest() {
        var request = new ServiceCatalogRequestDTO();
        request.setName(" Basic Service ");
        request.setPackagePrice(new BigDecimal("2499.00"));
        request.setEstimatedDurationMinutes(120);
        return request;
    }

    private ServiceRequestDTO serviceRequest() {
        var request = new ServiceRequestDTO();
        request.setServiceCatalogId(1L);
        request.setName(" Oil Change ");
        return request;
    }

    private ServiceItem item() {
        var item = new ServiceItem();
        item.setId(2L);
        item.setName("Oil Change");
        item.setServiceCatalog(catalog());
        return item;
    }

    @Test
    void catalogCreationTrimsNameAndDefaultsCurrencyAndStatus() {
        when(catalogs.saveAndFlush(any())).thenAnswer(i -> i.getArgument(0));
        var result = service.createCatalog(catalogRequest());
        assertEquals("Basic Service", result.getName());
        assertEquals("INR", result.getCurrency());
        assertEquals("active", result.getStatus());
        assertEquals(new BigDecimal("2499.00"), result.getPackagePrice());
        verify(catalogs).existsByNameIgnoreCaseAndDeletedAtIsNull("Basic Service");
    }

    @Test
    void duplicateCatalogNameReturns409() {
        when(catalogs.existsByNameIgnoreCaseAndDeletedAtIsNull("Basic Service")).thenReturn(true);
        var error =
                assertThrows(
                        ResponseStatusException.class,
                        () -> service.createCatalog(catalogRequest()));
        assertEquals(409, error.getStatusCode().value());
        verify(catalogs, never()).saveAndFlush(any());
    }

    @Test
    void catalogUpdatePreservesCurrencyAndStatusIfOmitted() {
        var catalog = catalog();
        catalog.setStatus("inactive");
        catalog.setCurrency("USD");
        when(catalogs.findForUpdate(1L)).thenReturn(Optional.of(catalog));
        when(catalogs.saveAndFlush(catalog)).thenReturn(catalog);
        var result = service.updateCatalog(1L, catalogRequest());
        assertEquals("inactive", result.getStatus());
        assertEquals("USD", result.getCurrency());
        verify(catalogs).existsByNameIgnoreCaseAndDeletedAtIsNullAndIdNot("Basic Service", 1L);
    }

    @Test
    void catalogCanBeDeactivatedWithoutDeletingChildren() {
        var catalog = catalog();
        when(catalogs.findForUpdate(1L)).thenReturn(Optional.of(catalog));
        when(catalogs.saveAndFlush(catalog)).thenReturn(catalog);
        var request = catalogRequest();
        request.setStatus("inactive");
        assertEquals("inactive", service.updateCatalog(1L, request).getStatus());
        assertNull(catalog.getDeletedAt());
        verifyNoInteractions(services);
    }

    @Test
    void missingCatalogReturns404() {
        when(catalogs.findByIdAndDeletedAtIsNull(1L)).thenReturn(Optional.empty());
        assertEquals(
                404,
                assertThrows(ResponseStatusException.class, () -> service.getCatalog(1L))
                        .getStatusCode()
                        .value());
    }

    @Test
    void catalogListUsesStatusAndPaging() {
        var pageable = PageRequest.of(0, 20, Sort.by("id").ascending());
        when(catalogs.search("active", pageable))
                .thenReturn(new PageImpl<>(List.of(catalog()), pageable, 1));
        assertEquals(1, service.listCatalogs("active", 0, 20).getTotalElements());
    }

    @Test
    void serviceCreationLinksCatalogAndDefaultsToPackageOnly() {
        when(catalogs.findByIdAndDeletedAtIsNull(1L)).thenReturn(Optional.of(catalog()));
        when(services.saveAndFlush(any())).thenAnswer(i -> i.getArgument(0));
        var result = service.createService(serviceRequest());
        assertEquals(1L, result.getServiceCatalogId());
        assertEquals("Oil Change", result.getName());
        assertFalse(result.isIndividuallyBookable());
        assertEquals("INR", result.getCurrency());
        verify(services)
                .existsByServiceCatalog_IdAndNameIgnoreCaseAndDeletedAtIsNull(1L, "Oil Change");
    }

    @Test
    void individuallyBookableServiceNeedsPrice() {
        when(catalogs.findByIdAndDeletedAtIsNull(1L)).thenReturn(Optional.of(catalog()));
        var request = serviceRequest();
        request.setIndividuallyBookable(true);
        assertEquals(
                400,
                assertThrows(ResponseStatusException.class, () -> service.createService(request))
                        .getStatusCode()
                        .value());
        verify(services, never()).saveAndFlush(any());
    }

    @Test
    void individuallyBookableServiceAcceptsZeroPrice() {
        when(catalogs.findByIdAndDeletedAtIsNull(1L)).thenReturn(Optional.of(catalog()));
        when(services.saveAndFlush(any())).thenAnswer(i -> i.getArgument(0));
        var request = serviceRequest();
        request.setIndividuallyBookable(true);
        request.setIndividualPrice(BigDecimal.ZERO);
        assertTrue(service.createService(request).isIndividuallyBookable());
    }

    @Test
    void duplicateServiceNameWithinCatalogReturns409() {
        when(catalogs.findByIdAndDeletedAtIsNull(1L)).thenReturn(Optional.of(catalog()));
        when(services.existsByServiceCatalog_IdAndNameIgnoreCaseAndDeletedAtIsNull(
                        1L, "Oil Change"))
                .thenReturn(true);
        assertEquals(
                409,
                assertThrows(
                                ResponseStatusException.class,
                                () -> service.createService(serviceRequest()))
                        .getStatusCode()
                        .value());
        verify(services, never()).saveAndFlush(any());
    }

    @Test
    void serviceCannotMoveToAnotherCatalog() {
        var item = item();
        when(services.findForUpdate(2L)).thenReturn(Optional.of(item));
        var request = serviceRequest();
        request.setServiceCatalogId(3L);
        assertEquals(
                400,
                assertThrows(
                                ResponseStatusException.class,
                                () -> service.updateService(2L, request))
                        .getStatusCode()
                        .value());
        verify(services, never()).saveAndFlush(any());
    }

    @Test
    void serviceDeactivationPreservesBookabilityWhenOmitted() {
        var item = item();
        item.setIndividuallyBookable(true);
        when(services.findForUpdate(2L)).thenReturn(Optional.of(item));
        when(services.saveAndFlush(item)).thenReturn(item);
        var request = serviceRequest();
        request.setStatus("inactive");
        request.setIndividualPrice(new BigDecimal("500.00"));
        var result = service.updateService(2L, request);
        assertEquals("inactive", result.getStatus());
        assertTrue(result.isIndividuallyBookable());
        assertNull(item.getDeletedAt());
    }

    @Test
    void retainedBookabilityStillRequiresPriceOnFullUpdate() {
        var item = item();
        item.setIndividuallyBookable(true);
        when(services.findForUpdate(2L)).thenReturn(Optional.of(item));
        assertEquals(
                400,
                assertThrows(
                                ResponseStatusException.class,
                                () -> service.updateService(2L, serviceRequest()))
                        .getStatusCode()
                        .value());
        verify(services, never()).saveAndFlush(any());
    }

    @Test
    void serviceOfDeletedCatalogReturns404() {
        var item = item();
        item.getServiceCatalog().setDeletedAt(OffsetDateTime.now());
        when(services.findByIdAndDeletedAtIsNull(2L)).thenReturn(Optional.of(item));
        assertEquals(
                404,
                assertThrows(ResponseStatusException.class, () -> service.getService(2L))
                        .getStatusCode()
                        .value());
    }

    @Test
    void servicesCanBeFilteredByCatalogStatusAndBookability() {
        var pageable = PageRequest.of(0, 20, Sort.by("id").ascending());
        when(catalogs.findByIdAndDeletedAtIsNull(1L)).thenReturn(Optional.of(catalog()));
        when(services.search(1L, "active", false, pageable))
                .thenReturn(new PageImpl<>(List.of(item()), pageable, 1));
        assertEquals(1, service.listServices(1L, "active", false, 0, 20).getTotalElements());
    }

    @Test
    void renamingCatalogToExistingNameReturns409() {
        when(catalogs.findForUpdate(1L)).thenReturn(Optional.of(catalog()));
        when(catalogs.existsByNameIgnoreCaseAndDeletedAtIsNullAndIdNot("Basic Service", 1L))
                .thenReturn(true);
        assertEquals(
                409,
                assertThrows(
                                ResponseStatusException.class,
                                () -> service.updateCatalog(1L, catalogRequest()))
                        .getStatusCode()
                        .value());
        verify(catalogs, never()).saveAndFlush(any());
    }

    @Test
    void renamingServiceToExistingNameReturns409() {
        when(services.findForUpdate(2L)).thenReturn(Optional.of(item()));
        when(services.existsByServiceCatalog_IdAndNameIgnoreCaseAndDeletedAtIsNullAndIdNot(
                        1L, "Oil Change", 2L))
                .thenReturn(true);
        assertEquals(
                409,
                assertThrows(
                                ResponseStatusException.class,
                                () -> service.updateService(2L, serviceRequest()))
                        .getStatusCode()
                        .value());
        verify(services, never()).saveAndFlush(any());
    }
}
