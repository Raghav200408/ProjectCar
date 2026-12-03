package com.Project.ProjectC.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import com.Project.ProjectC.entity.*;
import com.Project.ProjectC.model.VehicleRequestDTO;
import com.Project.ProjectC.repository.*;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.*;
import org.springframework.web.server.ResponseStatusException;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

@ExtendWith(MockitoExtension.class)
class VehicleServiceTest {
    @Mock VehicleRepository vehicles;
    @Mock UserRepository users;
    @InjectMocks VehicleService service;

    private User customer() {
        Role role = new Role();
        role.setName("customer");
        User user = new User();
        user.setId(1L);
        user.setRole(role);
        return user;
    }

    private VehicleRequestDTO request() {
        VehicleRequestDTO request = new VehicleRequestDTO();
        request.setCustomerId(1L);
        request.setMake(" BMW ");
        request.setModel(" 320d ");
        request.setManufacturingYear((short) 2020);
        request.setRegistrationNumber(" ka01ab1234 ");
        request.setRegistrationRegion(" Karnataka ");
        request.setImageBase64("data:image/jpeg;base64,dGVzdA==");
        return request;
    }

    private Vehicle vehicle() {
        Vehicle vehicle = new Vehicle();
        vehicle.setId(42L);
        vehicle.setCustomer(customer());
        return vehicle;
    }

    @Test
    void creationNormalizesFieldsAndLinksCustomer() {
        when(users.findByIdAndDeletedAtIsNull(1L)).thenReturn(Optional.of(customer()));
        when(vehicles.saveAndFlush(any()))
                .thenAnswer(
                        invocation -> {
                            Vehicle vehicle = invocation.getArgument(0);
                            vehicle.setId(42L);
                            return vehicle;
                        });
        var result = service.createVehicle(request());
        assertEquals(42L, result.getId());
        assertEquals(1L, result.getCustomerId());
        assertEquals("BMW", result.getMake());
        assertEquals("320d", result.getModel());
        assertEquals("KA01AB1234", result.getRegistrationNumber());
        assertEquals("Karnataka", result.getRegistrationRegion());
        assertEquals("active", result.getStatus());
    }

    @Test
    void registrationDetailsAreOptional() {
        when(users.findByIdAndDeletedAtIsNull(1L)).thenReturn(Optional.of(customer()));
        when(vehicles.saveAndFlush(any())).thenAnswer(invocation -> invocation.getArgument(0));
        var request = request();
        request.setRegistrationNumber(" ");
        request.setRegistrationRegion(null);
        assertNull(service.createVehicle(request).getRegistrationNumber());
    }

    @Test
    void nonCustomerCannotOwnVehicle() {
        User user = customer();
        user.getRole().setName("manager");
        when(users.findByIdAndDeletedAtIsNull(1L)).thenReturn(Optional.of(user));
        var error =
                assertThrows(ResponseStatusException.class, () -> service.createVehicle(request()));
        assertEquals(400, error.getStatusCode().value());
        verifyNoInteractions(vehicles);
    }

    @Test
    void missingCustomerReturns404() {
        when(users.findByIdAndDeletedAtIsNull(1L)).thenReturn(Optional.empty());
        var error =
                assertThrows(ResponseStatusException.class, () -> service.createVehicle(request()));
        assertEquals(404, error.getStatusCode().value());
        verifyNoInteractions(vehicles);
    }

    @org.junit.jupiter.params.ParameterizedTest
    @org.junit.jupiter.params.provider.ValueSource(strings = {"inactive", "suspended"})
    void inactiveCustomerCannotAddVehicle(String status) {
        User user = customer();
        user.setStatus(status);
        when(users.findByIdAndDeletedAtIsNull(1L)).thenReturn(Optional.of(user));
        assertThrows(ResponseStatusException.class, () -> service.createVehicle(request()));
        verifyNoInteractions(vehicles);
    }

    @Test
    void listFiltersByCustomerAndStatusWithPagination() {
        when(users.findByIdAndDeletedAtIsNull(1L)).thenReturn(Optional.of(customer()));
        var pageable = PageRequest.of(0, 20, Sort.by("id").ascending());
        when(vehicles.search(1L, "active", pageable))
                .thenReturn(new PageImpl<>(List.of(vehicle()), pageable, 1));
        var result = service.listVehicles(1L, "active", 0, 20);
        assertEquals(1L, result.getTotalElements());
        assertEquals(42L, result.getContent().get(0).getId());
    }

    @Test
    void missingVehicleReturns404() {
        when(vehicles.findByIdAndDeletedAtIsNull(42L)).thenReturn(Optional.empty());
        var error = assertThrows(ResponseStatusException.class, () -> service.getVehicle(42L));
        assertEquals(404, error.getStatusCode().value());
    }

    @Test
    void vehicleOfDeletedCustomerIsNotReturned() {
        Vehicle vehicle = vehicle();
        vehicle.getCustomer().setDeletedAt(OffsetDateTime.now());
        when(vehicles.findByIdAndDeletedAtIsNull(42L)).thenReturn(Optional.of(vehicle));
        assertThrows(ResponseStatusException.class, () -> service.getVehicle(42L));
    }

    @Test
    void deactivationWorksEvenIfOwnerAccountIsInactive() {
        Vehicle vehicle = vehicle();
        User user = customer();
        user.setStatus("inactive");
        when(users.findByIdAndDeletedAtIsNull(1L)).thenReturn(Optional.of(user));
        when(vehicles.findForUpdate(42L)).thenReturn(Optional.of(vehicle));
        when(vehicles.saveAndFlush(vehicle)).thenReturn(vehicle);
        var request = request();
        request.setStatus("inactive");
        assertEquals("inactive", service.updateVehicle(42L, request).getStatus());
        assertNull(vehicle.getDeletedAt());
        verify(vehicles, never()).delete(any());
    }

    @Test
    void ordinaryUpdatePreservesInactiveStatusWhenOmitted() {
        Vehicle vehicle = vehicle();
        vehicle.setStatus("inactive");
        when(users.findByIdAndDeletedAtIsNull(1L)).thenReturn(Optional.of(customer()));
        when(vehicles.findForUpdate(42L)).thenReturn(Optional.of(vehicle));
        when(vehicles.saveAndFlush(vehicle)).thenReturn(vehicle);
        assertEquals("inactive", service.updateVehicle(42L, request()).getStatus());
    }

    @Test
    void ordinaryUpdateCannotTransferOwnership() {
        Vehicle vehicle = vehicle();
        when(vehicles.findForUpdate(42L)).thenReturn(Optional.of(vehicle));
        var request = request();
        request.setCustomerId(2L);
        var error =
                assertThrows(
                        ResponseStatusException.class, () -> service.updateVehicle(42L, request));
        assertEquals(400, error.getStatusCode().value());
        assertEquals(1L, vehicle.getCustomer().getId());
        verify(vehicles, never()).saveAndFlush(any());
    }
}
