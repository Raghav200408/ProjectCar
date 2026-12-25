package com.Project.ProjectC.controller;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.Project.ProjectC.repository.BookingAssignmentRepository;
import com.Project.ProjectC.repository.BookingRepository;
import com.Project.ProjectC.repository.VehicleRepository;
import com.Project.ProjectC.security.AccessRules;
import com.Project.ProjectC.config.SecurityConfig;
import com.Project.ProjectC.model.*;
import com.Project.ProjectC.security.jwt.JwtUtil;
import com.Project.ProjectC.security.service.CustomUserDetailsService;
import com.Project.ProjectC.service.ServiceCatalogService;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.test.context.TestSecurityContextHolder;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpStatus;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.server.ResponseStatusException;

@WebMvcTest(ServiceCatalogController.class)
@Import({SecurityConfig.class, AccessRules.class})
class ServiceCatalogControllerTest {
    @BeforeEach
    void signInManager() {
        var authority = new SimpleGrantedAuthority("ROLE_MANAGER");
        TestSecurityContextHolder.setAuthentication(
                new UsernamePasswordAuthenticationToken("manager", "", List.of(authority)));
    }

    @AfterEach
    void signOut() {
        TestSecurityContextHolder.clearContext();
    }
    @Autowired MockMvc mvc;
    @MockitoBean VehicleRepository vehicleRecords;
    @MockitoBean BookingRepository bookingRecords;
    @MockitoBean BookingAssignmentRepository assignmentRecords;
    @MockitoBean ServiceCatalogService service;
    @MockitoBean JwtUtil jwtUtil;
    @MockitoBean CustomUserDetailsService userDetailsService;
    private static final String CATALOG =
            """
            {"name":"Basic Service","packagePrice":2499.00,"currency":"INR","estimatedDurationMinutes":120}
            """;
    private static final String SERVICE =
            """
            {"serviceCatalogId":1,"name":"Oil Change","individuallyBookable":true,"individualPrice":599.00,"estimatedDurationMinutes":30}
            """;

    @Test
    void createEndpointsReturn201WithoutAuthentication() throws Exception {
        mvc.perform(post("/api/serviceCatalogs").contentType("application/json").content(CATALOG))
                .andExpect(status().isCreated());
        mvc.perform(post("/api/services").contentType("application/json").content(SERVICE))
                .andExpect(status().isCreated());
        verify(service).createCatalog(any(ServiceCatalogRequestDTO.class));
        verify(service).createService(any(ServiceRequestDTO.class));
    }

    @Test
    void getAndListEndpointsUseDefaultsAndFilters() throws Exception {
        mvc.perform(get("/api/serviceCatalogs").param("status", "active"))
                .andExpect(status().isOk());
        mvc.perform(get("/api/serviceCatalogs/1")).andExpect(status().isOk());
        mvc.perform(
                        get("/api/services")
                                .param("serviceCatalogId", "1")
                                .param("status", "active")
                                .param("individuallyBookable", "true"))
                .andExpect(status().isOk());
        mvc.perform(get("/api/services/2")).andExpect(status().isOk());
        verify(service).listCatalogs("active", 0, 20);
        verify(service).getCatalog(1L);
        verify(service).listServices(1L, "active", true, 0, 20);
        verify(service).getService(2L);
    }

    @Test
    void updateEndpointsAcceptStatusInSameBody() throws Exception {
        mvc.perform(
                        put("/api/serviceCatalogs/1")
                                .contentType("application/json")
                                .content(CATALOG.replace("}", ",\"status\":\"inactive\"}")))
                .andExpect(status().isOk());
        mvc.perform(
                        put("/api/services/2")
                                .contentType("application/json")
                                .content(SERVICE.replace("}", ",\"status\":\"inactive\"}")))
                .andExpect(status().isOk());
        verify(service)
                .updateCatalog(eq(1L), argThat(request -> "inactive".equals(request.getStatus())));
        verify(service)
                .updateService(eq(2L), argThat(request -> "inactive".equals(request.getStatus())));
    }

    @Test
    void schemaStyleBooleanNameIsAlsoAccepted() throws Exception {
        mvc.perform(
                        post("/api/services")
                                .contentType("application/json")
                                .content(
                                        SERVICE.replace(
                                                "individuallyBookable", "isIndividuallyBookable")))
                .andExpect(status().isCreated());
        verify(service)
                .createService(
                        argThat(request -> Boolean.TRUE.equals(request.getIndividuallyBookable())));
    }

    @Test
    void invalidCatalogValuesReturn400() throws Exception {
        String[] bodies = {
            "{}",
            CATALOG.replace("2499.00", "-1"),
            CATALOG.replace("2499.00", "1.001"),
            CATALOG.replace("2499.00", "10000000000.00"),
            CATALOG.replace("INR", "inr"),
            CATALOG.replace("120", "0"),
            CATALOG.replace("Basic Service", " "),
            CATALOG.replace("}", ",\"status\":\"suspended\"}")
        };
        for (String body : bodies) {
            mvc.perform(post("/api/serviceCatalogs").contentType("application/json").content(body))
                    .andExpect(status().isBadRequest());
        }
        verifyNoInteractions(service);
    }

    @Test
    void invalidServiceValuesReturn400() throws Exception {
        String[] bodies = {
            "{}",
            SERVICE.replace("599.00", "-1"),
            SERVICE.replace("599.00", "1.001"),
            SERVICE.replace("599.00", "10000000000.00"),
            SERVICE.replace("\"serviceCatalogId\":1", "\"serviceCatalogId\":0"),
            SERVICE.replace("Oil Change", " "),
            SERVICE.replace("\"estimatedDurationMinutes\":30", "\"estimatedDurationMinutes\":-1"),
            SERVICE.replace("}", ",\"status\":\"deleted\"}")
        };
        for (String body : bodies) {
            mvc.perform(post("/api/services").contentType("application/json").content(body))
                    .andExpect(status().isBadRequest());
        }
        verifyNoInteractions(service);
    }

    @Test
    void invalidIdsFiltersAndPagingReturn400() throws Exception {
        for (String path :
                new String[] {
                    "/api/serviceCatalogs/0",
                    "/api/services/0",
                    "/api/serviceCatalogs?status=deleted",
                    "/api/serviceCatalogs?page=-1",
                    "/api/serviceCatalogs?size=101",
                    "/api/services?serviceCatalogId=0",
                    "/api/services?size=0",
                    "/api/services?status=deleted"
                }) {
            mvc.perform(get(path)).andExpect(status().isBadRequest());
        }
        verifyNoInteractions(service);
    }

    @Test
    void missingRecordsAndDuplicatesPreserveErrorStatus() throws Exception {
        when(service.getCatalog(1L))
                .thenThrow(new ResponseStatusException(HttpStatus.NOT_FOUND, "Catalog not found."));
        when(service.createService(any()))
                .thenThrow(
                        new ResponseStatusException(
                                HttpStatus.CONFLICT,
                                "Service name already exists in this catalog."));
        mvc.perform(get("/api/serviceCatalogs/1"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Catalog not found."));
        mvc.perform(post("/api/services").contentType("application/json").content(SERVICE))
                .andExpect(status().isConflict());
    }
}
