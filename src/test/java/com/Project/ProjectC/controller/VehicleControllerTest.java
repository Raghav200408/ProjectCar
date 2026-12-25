package com.Project.ProjectC.controller;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.Project.ProjectC.repository.BookingAssignmentRepository;
import com.Project.ProjectC.repository.BookingRepository;
import com.Project.ProjectC.repository.VehicleRepository;
import com.Project.ProjectC.security.AccessRules;
import com.Project.ProjectC.security.ManagerByDefault;
import com.Project.ProjectC.config.SecurityConfig;
import com.Project.ProjectC.entity.*;
import com.Project.ProjectC.model.VehicleResponseDTO;
import com.Project.ProjectC.security.jwt.JwtUtil;
import com.Project.ProjectC.security.service.CustomUserDetailsService;
import com.Project.ProjectC.service.VehicleService;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(VehicleController.class)
@Import({SecurityConfig.class, AccessRules.class, ManagerByDefault.class})
class VehicleControllerTest {
    @Autowired MockMvc mvc;
    @MockitoBean VehicleRepository vehicleRecords;
    @MockitoBean BookingRepository bookingRecords;
    @MockitoBean BookingAssignmentRepository assignmentRecords;
    @MockitoBean VehicleService service;
    @MockitoBean JwtUtil jwtUtil;
    @MockitoBean CustomUserDetailsService userDetailsService;
    private static final String BODY =
            """
            {"customerId":1,"make":"BMW","model":"320d","manufacturingYear":2020,"registrationNumber":"KA01AB1234"}
            """;

    @Test
    void createReturns201() throws Exception {
        User customer = new User();
        customer.setId(1L);
        customer.setPassword("private-hash");
        Vehicle vehicle = new Vehicle();
        vehicle.setId(42L);
        vehicle.setCustomer(customer);
        when(service.createVehicle(any())).thenReturn(new VehicleResponseDTO(vehicle));
        mvc.perform(post("/api/vehicles").contentType("application/json").content(BODY))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(42))
                .andExpect(jsonPath("$.customerId").value(1))
                .andExpect(jsonPath("$.customer").doesNotExist())
                .andExpect(jsonPath("$.password").doesNotExist());
    }

    @Test
    void listingAndDetailReturnOk() throws Exception {
        mvc.perform(get("/api/vehicles").param("customerId", "1").param("status", "active"))
                .andExpect(status().isOk());
        mvc.perform(get("/api/vehicles/42")).andExpect(status().isOk());
        verify(service).listVehicles(1L, "active", 0, 20);
        verify(service).getVehicle(42L);
    }

    @Test
    void updateCarriesStatusInSameRequest() throws Exception {
        mvc.perform(
                        put("/api/vehicles/42")
                                .contentType("application/json")
                                .content(BODY.replace("}", ",\"status\":\"inactive\"}")))
                .andExpect(status().isOk());
        verify(service)
                .updateVehicle(eq(42L), argThat(request -> "inactive".equals(request.getStatus())));
    }

    @Test
    void invalidBodyFieldsReturn400() throws Exception {
        String[] bodies = {
            "{}",
            BODY.replace("2020", "1899"),
            BODY.replace("2020", "2201"),
            BODY.replace("\"make\":\"BMW\"", "\"make\":\" \""),
            BODY.replace("\"customerId\":1", "\"customerId\":0"),
            BODY.replace("}", ",\"status\":\"suspended\"}")
        };
        for (String body : bodies) {
            mvc.perform(post("/api/vehicles").contentType("application/json").content(body))
                    .andExpect(status().isBadRequest());
        }
        verifyNoInteractions(service);
    }

    @Test
    void invalidQueryOrIdReturns400() throws Exception {
        for (String query :
                new String[] {"customerId=0", "status=deleted", "page=-1", "size=101", "size=0"}) {
            mvc.perform(get("/api/vehicles?" + query)).andExpect(status().isBadRequest());
        }
        mvc.perform(get("/api/vehicles/0")).andExpect(status().isBadRequest());
        verifyNoInteractions(service);
    }

    @Test
    void missingVehicleErrorIsReturned() throws Exception {
        when(service.getVehicle(42L))
                .thenThrow(
                        new org.springframework.web.server.ResponseStatusException(
                                org.springframework.http.HttpStatus.NOT_FOUND,
                                "Vehicle not found."));
        mvc.perform(get("/api/vehicles/42"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Vehicle not found."));
    }
}
