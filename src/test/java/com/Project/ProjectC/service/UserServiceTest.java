package com.Project.ProjectC.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import com.Project.ProjectC.entity.*;
import com.Project.ProjectC.model.*;
import com.Project.ProjectC.repository.*;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.server.ResponseStatusException;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {
    @Mock UserRepository users;
    @Mock RoleRepository roles;
    @Mock ManagerProfileRepository managers;
    @Mock TechnicianProfileRepository technicians;
    @Mock PasswordEncoder encoder;
    @InjectMocks UserService service;

    private User existingUser(String roleName) {
        Role role = new Role();
        role.setName(roleName);
        User user = new User();
        user.setId(42L);
        user.setRole(role);
        user.setEmail("owner@example.com");
        user.setFirstName("Raghav");
        user.setPassword("existing-hash");
        return user;
    }

    private CustomerRegisterRequestDTO updateRequest() {
        CustomerRegisterRequestDTO request = new CustomerRegisterRequestDTO();
        request.setFirstName(" Arun ");
        request.setEmail("OWNER@Example.com");
        request.setPhone("9876543210");
        return request;
    }

    @Test
    void listUsersAppliesFiltersAndPagination() {

        var pageable = PageRequest.of(1, 5, Sort.by("id").ascending());
        User user = existingUser("technician");
        TechnicianProfile profile = new TechnicianProfile();
        profile.setId(7L);
        profile.setUser(user);
        profile.setEmployeeCode("TECH-7");
        profile.setSpecialization("Electrical");
        when(users.search("technician", "active", pageable))
                .thenReturn(new PageImpl<>(List.of(user), pageable, 6));
        when(technicians.findByUser_IdIn(List.of(42L))).thenReturn(List.of(profile));
        var result = service.listUsers("technician", "active", 1, 5);
        assertEquals(6, result.getTotalElements());
        assertEquals(2, result.getTotalPages());
        assertEquals(1, result.getNumber());
        assertEquals("technician", result.getContent().get(0).getRole());
        assertEquals(7L, result.getContent().get(0).getProfileId());
        assertEquals("TECH-7", result.getContent().get(0).getEmployeeCode());
    }

    @Test
    void registrationStillRequiresPasswordWhenDtoIsAlsoUsedForUpdates() {
        var request = updateRequest();
        var error =
                assertThrows(
                        ResponseStatusException.class, () -> service.registerCustomer(request));
        assertEquals(400, error.getStatusCode().value());
        verifyNoInteractions(users, encoder);
    }

    @Test
    void updateCustomerDoesNotChangePassword() {
        User user = existingUser("customer");
        when(users.findForUpdate(42L)).thenReturn(Optional.of(user));
        when(users.saveAndFlush(user)).thenReturn(user);
        var request = updateRequest();
        request.setPassword("NewPassword@123");
        service.updateCustomer(42L, request);
        assertEquals("existing-hash", user.getPassword());
        verifyNoInteractions(encoder);
    }

    @Test
    void omittingStatusPreservesExistingSuspension() {
        User user = existingUser("customer");
        user.setStatus("suspended");
        when(users.findForUpdate(42L)).thenReturn(Optional.of(user));
        when(users.saveAndFlush(user)).thenReturn(user);
        assertEquals("suspended", service.updateCustomer(42L, updateRequest()).getStatus());
    }

    @Test
    void userDetailsIncludeManagerProfile() {
        User user = existingUser("manager");
        ManagerProfile profile = new ManagerProfile();
        profile.setId(8L);
        profile.setUser(user);
        profile.setDepartment("Operations");
        when(users.findByIdAndDeletedAtIsNull(42L)).thenReturn(Optional.of(user));
        when(managers.findByUser_Id(42L)).thenReturn(Optional.of(profile));
        var result = service.getUser(42L);
        assertEquals("Operations", result.getDepartment());
        assertNull(result.getSpecialization());
    }

    @Test
    void missingOrDeletedUserReturns404() {
        when(users.findByIdAndDeletedAtIsNull(42L)).thenReturn(Optional.empty());
        var error = assertThrows(ResponseStatusException.class, () -> service.getUser(42L));
        assertEquals(404, error.getStatusCode().value());
    }

    @Test
    void updateNormalizesFieldsAndPreservesPasswordRoleAndStatus() {
        User user = existingUser("customer");
        when(users.findForUpdate(42L)).thenReturn(Optional.of(user));
        when(users.saveAndFlush(user)).thenReturn(user);
        var result = service.updateUser(42L, updateRequest());
        assertEquals("Arun", result.getFirstName());
        assertEquals("owner@example.com", result.getEmail());
        assertEquals("customer", result.getRole());
        assertEquals("active", result.getStatus());
        assertEquals("existing-hash", user.getPassword());
        assertNull(result.getLastName());
        verify(users).existsByEmailIgnoreCaseAndDeletedAtIsNullAndIdNot("owner@example.com", 42L);
    }

    @Test
    void customerCannotChangeEmailWithoutVerification() {
        User user = existingUser("customer");
        when(users.findForUpdate(42L)).thenReturn(Optional.of(user));
        var request = updateRequest();
        request.setEmail("arun@example.com");
        var error =
                assertThrows(ResponseStatusException.class, () -> service.updateUser(42L, request));
        assertEquals(400, error.getStatusCode().value());
        assertEquals("owner@example.com", user.getEmail());
    }

    @Test
    void duplicateEmailOnUpdateReturns409WithoutChangingUser() {
        User user = existingUser("customer");
        when(users.findForUpdate(42L)).thenReturn(Optional.of(user));
        when(users.existsByEmailIgnoreCaseAndDeletedAtIsNullAndIdNot("arun@example.com", 42L))
                .thenReturn(true);
        var error =
                assertThrows(
                        ResponseStatusException.class,
                        () -> service.changeVerifiedEmail(42L, "arun@example.com"));
        assertEquals(409, error.getStatusCode().value());
        assertEquals("owner@example.com", user.getEmail());
        verify(users, never()).saveAndFlush(any());
    }

    @Test
    void duplicatePhoneOnUpdateReturns409() {
        when(users.findForUpdate(42L)).thenReturn(Optional.of(existingUser("customer")));
        when(users.existsByPhoneAndDeletedAtIsNullAndIdNot("9876543210", 42L)).thenReturn(true);
        var error =
                assertThrows(
                        ResponseStatusException.class,
                        () -> service.updateUser(42L, updateRequest()));
        assertEquals(409, error.getStatusCode().value());
        verify(users, never()).saveAndFlush(any());
    }

    @org.junit.jupiter.params.ParameterizedTest
    @org.junit.jupiter.params.provider.ValueSource(strings = {"active", "inactive", "suspended"})
    void statusCanBeChangedWithoutDeletingHistory(String status) {
        User user = existingUser("customer");
        when(users.findForUpdate(42L)).thenReturn(Optional.of(user));
        when(users.saveAndFlush(user)).thenReturn(user);

        var request = updateRequest();
        request.setStatus(status);
        assertEquals(status, service.updateCustomer(42L, request).getStatus());
        assertNull(user.getDeletedAt());
        verify(users, never()).delete(any());
    }

    @Test
    void profileRequestForWrongRoleReturns404() {
        when(users.findByIdAndDeletedAtIsNull(42L))
                .thenReturn(Optional.of(existingUser("customer")));
        var error =
                assertThrows(ResponseStatusException.class, () -> service.getManagerProfile(42L));
        assertEquals(404, error.getStatusCode().value());
        verifyNoInteractions(managers);
    }

    @Test
    void managerProfileCanBeUpdatedByUserId() {
        User user = existingUser("manager");
        ManagerProfile profile = new ManagerProfile();
        profile.setId(8L);
        profile.setUser(user);
        when(users.findForUpdate(42L)).thenReturn(Optional.of(user));
        when(managers.findByUser_Id(42L)).thenReturn(Optional.of(profile));
        when(managers.saveAndFlush(profile)).thenReturn(profile);
        ManagerRegisterRequestDTO request = new ManagerRegisterRequestDTO();
        request.setFirstName("Arun");
        request.setEmail("owner@example.com");
        request.setEmployeeCode(" MGR001 ");
        request.setDesignation(" Manager ");
        request.setDepartment("Operations");
        request.setStatus("suspended");
        var result = service.updateManagerProfile(42L, request);
        assertEquals("suspended", result.getStatus());
        assertEquals("MGR001", result.getEmployeeCode());
        assertEquals("Manager", result.getDesignation());
        assertEquals(42L, result.getId());
        verify(managers).existsByEmployeeCodeAndIdNot("MGR001", 8L);
    }

    @Test
    void duplicateManagerEmployeeCodeReturns409() {
        User user = existingUser("manager");
        ManagerProfile profile = new ManagerProfile();
        profile.setId(8L);
        profile.setUser(user);
        when(users.findForUpdate(42L)).thenReturn(Optional.of(user));
        when(managers.findByUser_Id(42L)).thenReturn(Optional.of(profile));
        when(managers.existsByEmployeeCodeAndIdNot("MGR001", 8L)).thenReturn(true);
        ManagerRegisterRequestDTO request = new ManagerRegisterRequestDTO();
        request.setFirstName("Arun");
        request.setEmail("owner@example.com");
        request.setEmployeeCode("MGR001");
        var error =
                assertThrows(
                        ResponseStatusException.class,
                        () -> service.updateManagerProfile(42L, request));
        assertEquals(409, error.getStatusCode().value());
        verify(managers, never()).saveAndFlush(any());
    }

    @Test
    void technicianProfileUpdatesAvailabilityAndExperience() {
        User user = existingUser("technician");
        TechnicianProfile profile = new TechnicianProfile();
        profile.setId(9L);
        profile.setUser(user);
        when(users.findForUpdate(42L)).thenReturn(Optional.of(user));
        when(technicians.findByUser_Id(42L)).thenReturn(Optional.of(profile));
        when(technicians.saveAndFlush(profile)).thenReturn(profile);
        TechnicianRegisterRequestDTO request = new TechnicianRegisterRequestDTO();
        request.setFirstName("Anita");
        request.setEmail("owner@example.com");
        request.setEmployeeCode("TECH001");
        request.setAvailabilityStatus("on_leave");
        request.setSpecialization(" Engine diagnostics ");
        request.setExperienceYears((short) 5);
        request.setStatus("inactive");
        var result = service.updateTechnicianProfile(42L, request);
        assertEquals("inactive", result.getStatus());
        assertEquals("on_leave", result.getAvailabilityStatus());
        assertEquals("Engine diagnostics", result.getSpecialization());
        assertEquals((short) 5, result.getExperienceYears());
    }

    private <T extends RegisterRequestDTO> T request(T request) {
        request.setFirstName(" Raghav ");
        request.setEmail("OWNER@Example.com");
        request.setPassword("ValidPassword1!");
        return request;
    }

    private void configureSave(String roleName) {
        Role role = new Role();
        role.setName(roleName);
        when(roles.findByName(roleName)).thenReturn(Optional.of(role));
        when(encoder.encode("ValidPassword1!")).thenReturn("encoded-password");
        when(users.saveAndFlush(any(User.class)))
                .thenAnswer(
                        invocation -> {
                            User user = invocation.getArgument(0);
                            user.setId(42L);
                            return user;
                        });
    }

    @Test
    void customerIsNormalizedAndPasswordIsEncoded() {
        configureSave("customer");
        UserResponseDTO response =
                service.registerCustomer(request(new CustomerRegisterRequestDTO()));
        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        verify(users).saveAndFlush(captor.capture());
        assertEquals("owner@example.com", response.getEmail());
        assertEquals("customer", response.getRole());
        assertEquals("Raghav", response.getFirstName());
        assertEquals("encoded-password", captor.getValue().getPassword());
        verifyNoInteractions(managers, technicians);
    }

    @Test
    void managerCreatesLinkedProfile() {
        configureSave("manager");
        ManagerRegisterRequestDTO request = request(new ManagerRegisterRequestDTO());
        request.setEmployeeCode(" M001 ");
        request.setDepartment("Operations");
        service.registerManager(request);
        ArgumentCaptor<ManagerProfile> captor = ArgumentCaptor.forClass(ManagerProfile.class);
        verify(managers).saveAndFlush(captor.capture());
        assertEquals(42L, captor.getValue().getUser().getId());
        assertEquals("M001", captor.getValue().getEmployeeCode());
        assertEquals("Operations", captor.getValue().getDepartment());
    }

    @Test
    void technicianCreatesAvailableProfile() {
        configureSave("technician");
        TechnicianRegisterRequestDTO request = request(new TechnicianRegisterRequestDTO());
        request.setEmployeeCode("T001");
        request.setExperienceYears((short) 5);
        service.registerTechnician(request);
        ArgumentCaptor<TechnicianProfile> captor = ArgumentCaptor.forClass(TechnicianProfile.class);
        verify(technicians).saveAndFlush(captor.capture());
        assertEquals(42L, captor.getValue().getUser().getId());
        assertEquals("available", captor.getValue().getAvailabilityStatus());
        assertEquals((short) 5, captor.getValue().getExperienceYears());
    }

    @Test
    void duplicateEmailDoesNotWriteUser() {
        when(users.existsByEmailIgnoreCaseAndDeletedAtIsNull("owner@example.com")).thenReturn(true);
        ResponseStatusException exception =
                assertThrows(
                        ResponseStatusException.class,
                        () -> service.registerCustomer(request(new CustomerRegisterRequestDTO())));
        assertEquals(409, exception.getStatusCode().value());
        verify(users, never()).saveAndFlush(any());
    }

    @Test
    void duplicatePhoneDoesNotWriteUser() {
        CustomerRegisterRequestDTO request = request(new CustomerRegisterRequestDTO());
        request.setPhone("9876543210");
        when(users.existsByPhoneAndDeletedAtIsNull("9876543210")).thenReturn(true);
        assertThrows(ResponseStatusException.class, () -> service.registerCustomer(request));
        verify(users, never()).saveAndFlush(any());
    }

    @Test
    void duplicateEmployeeCodeDoesNotWriteUser() {
        ManagerRegisterRequestDTO request = request(new ManagerRegisterRequestDTO());
        request.setEmployeeCode("M001");
        when(managers.existsByEmployeeCode("M001")).thenReturn(true);
        assertThrows(ResponseStatusException.class, () -> service.registerManager(request));
        verifyNoInteractions(users, encoder);
    }

    @Test
    void missingSeedRoleReturnsServiceUnavailable() {
        when(roles.findByName("customer")).thenReturn(Optional.empty());
        ResponseStatusException exception =
                assertThrows(
                        ResponseStatusException.class,
                        () -> service.registerCustomer(request(new CustomerRegisterRequestDTO())));
        assertEquals(503, exception.getStatusCode().value());
        verify(users, never()).saveAndFlush(any());
    }
}
