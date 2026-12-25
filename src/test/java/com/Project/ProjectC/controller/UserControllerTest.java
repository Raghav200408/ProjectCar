package com.Project.ProjectC.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.Project.ProjectC.repository.BookingAssignmentRepository;
import com.Project.ProjectC.repository.BookingRepository;
import com.Project.ProjectC.repository.VehicleRepository;
import com.Project.ProjectC.security.AccessRules;
import com.Project.ProjectC.config.SecurityConfig;
import com.Project.ProjectC.entity.Role;
import com.Project.ProjectC.entity.User;
import com.Project.ProjectC.security.service.CustomUserDetails;
import com.Project.ProjectC.model.*;
import com.Project.ProjectC.security.jwt.JwtUtil;
import com.Project.ProjectC.security.service.CustomUserDetailsService;
import com.Project.ProjectC.service.UserService;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.test.context.TestSecurityContextHolder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(UserController.class)
@Import({SecurityConfig.class, AccessRules.class})
class UserControllerTest {
    @BeforeEach
    void signInManager() {
        Role role = new Role();
        role.setName("manager");
        User user = new User();
        user.setId(42L);
        user.setEmail("manager@example.com");
        user.setPassword("unused");
        user.setStatus("active");
        user.setRole(role);
        CustomUserDetails principal = new CustomUserDetails(user);
        TestSecurityContextHolder.setAuthentication(
                new UsernamePasswordAuthenticationToken(principal, "", principal.getAuthorities()));
    }

    @AfterEach
    void signOut() {
        TestSecurityContextHolder.clearContext();
    }
    @Autowired MockMvc mvc;
    @MockitoBean VehicleRepository vehicleRecords;
    @MockitoBean BookingRepository bookingRecords;
    @MockitoBean BookingAssignmentRepository assignmentRecords;
    @MockitoBean UserService service;
    @MockitoBean JwtUtil jwtUtil;
    @MockitoBean CustomUserDetailsService userDetailsService;

    @Test
    void roleSpecificUpdatesReuseRegistrationDtosWithoutRequiringPasswords() throws Exception {
        String common = "{\"firstName\":\"Arun\",\"email\":\"arun@example.com\"}";
        mvc.perform(put("/api/users/customer/42").contentType("application/json").content(common))
                .andExpect(status().isOk());
        mvc.perform(
                        put("/api/users/manager/42")
                                .contentType("application/json")
                                .content(common.replace("}", ",\"employeeCode\":\"MGR001\"}")))
                .andExpect(status().isOk());
        mvc.perform(
                        put("/api/users/technician/42")
                                .contentType("application/json")
                                .content(common.replace("}", ",\"employeeCode\":\"TECH001\"}")))
                .andExpect(status().isOk());
        verify(service).updateCustomer(eq(42L), any(CustomerRegisterRequestDTO.class));
        verify(service).updateManagerProfile(eq(42L), any(ManagerRegisterRequestDTO.class));
        verify(service).updateTechnicianProfile(eq(42L), any(TechnicianRegisterRequestDTO.class));
    }

    @Test
    void managementReadsAndUpdatesReturnOk() throws Exception {
        mvc.perform(get("/api/users").param("role", "technician").param("status", "active"))
                .andExpect(status().isOk());
        mvc.perform(get("/api/users/42")).andExpect(status().isOk());
        mvc.perform(get("/api/users/42/manager-profile")).andExpect(status().isOk());
        mvc.perform(get("/api/users/42/technician-profile")).andExpect(status().isOk());
        mvc.perform(
                        put("/api/users/42")
                                .contentType("application/json")
                                .content(
                                        "{\"firstName\":\"Arun\",\"email\":\"arun@example.com\",\"phone\":\"9876543210\"}"))
                .andExpect(status().isOk());

        mvc.perform(
                        put("/api/users/42/manager-profile")
                                .contentType("application/json")
                                .content(
                                        "{\"firstName\":\"Arun\",\"email\":\"arun@example.com\",\"employeeCode\":\"MGR001\",\"department\":\"Operations\"}"))
                .andExpect(status().isOk());
        mvc.perform(
                        put("/api/users/42/technician-profile")
                                .contentType("application/json")
                                .content(
                                        "{\"firstName\":\"Anita\",\"email\":\"anita@example.com\",\"employeeCode\":\"TECH001\",\"availabilityStatus\":\"on_leave\",\"experienceYears\":5}"))
                .andExpect(status().isOk());
        verify(service).getManagerProfile(42L);
        verify(service).getTechnicianProfile(42L);
        verify(service).updateManagerProfile(eq(42L), any());
        verify(service).updateTechnicianProfile(eq(42L), any());
    }

    @Test
    void invalidFiltersAndPaginationReturn400() throws Exception {
        for (String query :
                new String[] {"role=admin", "status=deleted", "page=-1", "size=0", "size=101"}) {
            mvc.perform(get("/api/users?" + query)).andExpect(status().isBadRequest());
        }
        verifyNoInteractions(service);
    }

    @Test
    void invalidUserUpdateReturns400() throws Exception {
        mvc.perform(
                        put("/api/users/42")
                                .contentType("application/json")
                                .content(
                                        "{\"firstName\":\""
                                            + " \",\"email\":\"invalid\",\"phone\":\"+919876543210\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.phone").exists());
        verifyNoInteractions(service);
    }

    @Test
    void invalidStatusAndTechnicianProfileReturn400() throws Exception {
        for (String role : new String[] {"customer", "manager", "technician"}) {
            mvc.perform(
                            put("/api/users/" + role + "/42")
                                    .contentType("application/json")
                                    .content(
                                            "{\"firstName\":\"Arun\",\"email\":\"arun@example.com\",\"employeeCode\":\"EMP001\",\"status\":\"deleted\"}"))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.errors.status").exists());
        }
        mvc.perform(
                        put("/api/users/42/technician-profile")
                                .contentType("application/json")
                                .content(
                                        "{\"employeeCode\":\"TECH001\",\"availabilityStatus\":\"busy\",\"experienceYears\":-1}"))
                .andExpect(status().isBadRequest());
        verifyNoInteractions(service);
    }

    @Test
    void statusIsPassedThroughRoleSpecificUpdates() throws Exception {
        String body =
                "{\"firstName\":\"Arun\",\"email\":\"arun@example.com\",\"employeeCode\":\"EMP001\",\"status\":\"inactive\"}";
        for (String role : new String[] {"customer", "manager", "technician"}) {
            mvc.perform(
                            put("/api/users/" + role + "/42")
                                    .contentType("application/json")
                                    .content(body))
                    .andExpect(status().isOk());
        }
        verify(service)
                .updateCustomer(
                        eq(42L), argThat(request -> "inactive".equals(request.getStatus())));
        verify(service)
                .updateManagerProfile(
                        eq(42L), argThat(request -> "inactive".equals(request.getStatus())));
        verify(service)
                .updateTechnicianProfile(
                        eq(42L), argThat(request -> "inactive".equals(request.getStatus())));
    }

    @Test
    void invalidIdReturns400AndMissingUserReturns404() throws Exception {
        mvc.perform(get("/api/users/0")).andExpect(status().isBadRequest());
        when(service.getUser(42L))
                .thenThrow(
                        new org.springframework.web.server.ResponseStatusException(
                                org.springframework.http.HttpStatus.NOT_FOUND, "User not found."));
        mvc.perform(get("/api/users/42"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("User not found."));
    }

    private static final String CUSTOMER =
            """
            {"firstName":"Raghav","email":"owner@example.com","password":"ValidPassword1!","phone":"9876543210"}
            """;
    private static final String STAFF =
            """
            {"firstName":"Raghav","email":"staff@example.com","password":"ValidPassword1!","employeeCode":"E001"}
            """;

    @Test
    void anonymousCustomerCanRegister() throws Exception {
        mvc.perform(
                        post("/api/users/register/customer")
                                .contentType("application/json")
                                .content(CUSTOMER))
                .andExpect(status().isCreated());
        verify(service).registerCustomer(any());
    }

    @Test
    void countryCodeAndInvalidPhoneNumbersAreRejected() throws Exception {
        for (String phone :
                new String[] {"+919876543210", "919876543210", "987654321", "98765abc10"}) {
            mvc.perform(
                            post("/api/users/register/customer")
                                    .contentType("application/json")
                                    .content(CUSTOMER.replace("9876543210", phone)))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.errors.phone").exists());
        }
        verifyNoInteractions(service);
    }

    @Test
    void invalidRequestIsRejected() throws Exception {
        mvc.perform(
                        post("/api/users/register/customer")
                                .contentType("application/json")
                                .content("{\"email\":\"invalid\",\"password\":\"short\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.firstName").exists());
        verifyNoInteractions(service);
    }

    @Test
    void anonymousCanRegisterBothStaffRoles() throws Exception {
        for (String role : new String[] {"manager", "technician"}) {
            mvc.perform(
                            post("/api/users/register/" + role)
                                    .contentType("application/json")
                                    .content(STAFF))
                    .andExpect(status().isCreated());
        }
        verify(service).registerManager(any());
        verify(service).registerTechnician(any());
    }

    @Test
    void missingEmployeeCodeIsRejected() throws Exception {
        mvc.perform(
                        post("/api/users/register/technician")
                                .contentType("application/json")
                                .content(CUSTOMER))
                .andExpect(status().isBadRequest());
        verifyNoInteractions(service);
    }
}
