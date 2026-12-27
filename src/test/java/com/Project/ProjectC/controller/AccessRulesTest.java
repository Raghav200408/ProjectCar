package com.Project.ProjectC.controller;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.Project.ProjectC.config.SecurityConfig;
import com.Project.ProjectC.model.BookingResponseDTO;
import com.Project.ProjectC.repository.*;
import com.Project.ProjectC.security.AccessRules;
import com.Project.ProjectC.security.TestUsers;
import com.Project.ProjectC.security.jwt.JwtUtil;
import com.Project.ProjectC.security.service.*;
import com.Project.ProjectC.service.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpMethod;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

/** Customer 1 owns vehicle 11 and booking 21. Technician 5 has assignment 31. */
@WebMvcTest({
    UserController.class,
    VehicleController.class,
    BookingController.class,
    BookingAssignmentController.class,
    BookingInspectionController.class
})
@Import({SecurityConfig.class, AccessRules.class})
class AccessRulesTest {
    @Autowired MockMvc mvc;
    @MockitoBean UserService userService;
    @MockitoBean VehicleService vehicleService;
    @MockitoBean BookingService bookingService;
    @MockitoBean BookingProgressService progressService;
    @MockitoBean BookingAssignmentService assignmentService;
    @MockitoBean BookingInspectionService inspectionService;
    @MockitoBean VehicleRepository vehicles;
    @MockitoBean BookingRepository bookings;
    @MockitoBean BookingAssignmentRepository assignments;
    @MockitoBean JwtUtil jwtUtil;
    @MockitoBean CustomUserDetailsService userDetailsService;

    private static final CustomUserDetails CUSTOMER = TestUsers.user(1, "customer");
    private static final CustomUserDetails TECHNICIAN = TestUsers.user(5, "technician");
    private static final CustomUserDetails MANAGER = TestUsers.user(9, "manager");
    private static final String PERSON = "{\"firstName\":\"A\",\"email\":\"a@example.com\"}";
    private static final String VEHICLE =
            "{\"customerId\":1,\"make\":\"BMW\",\"model\":\"320d\","
                    + "\"manufacturingYear\":2020,\"registrationNumber\":\"KA01AB1234\"}";
    private static final String BOOKING =
            "{\"customerId\":1,\"vehicleId\":11,\"serviceId\":2,"
                    + "\"preferredDate\":\"2030-01-01\",\"preferredTime\":\"10:00 AM\","
                    + "\"preferredContactMethod\":\"phone\",\"bookingPrice\":1,\"managerNotes\":\"x\"}";

    private void records() {
        when(vehicles.existsByIdAndCustomer_Id(11L, 1L)).thenReturn(true);
        when(bookings.existsByIdAndCustomer_Id(21L, 1L)).thenReturn(true);
        when(assignments.existsByIdAndTechnicianProfile_User_Id(31L, 5L)).thenReturn(true);
        when(assignments.existsByBooking_Customer_IdAndTechnicianProfile_User_Id(1L, 5L))
                .thenReturn(true);
    }

    @ParameterizedTest
    @CsvSource({
        "GET,/api/users",
        "GET,/api/users/1",
        "GET,/api/users/1/manager-profile",
        "PUT,/api/users/1",
        "PUT,/api/users/customer/1",
        "PUT,/api/users/manager/1",
        "POST,/api/users/register/manager",
        "POST,/api/users/register/technician",
        "GET,/api/vehicles",
        "GET,/api/vehicles/11",
        "POST,/api/vehicles",
        "PUT,/api/vehicles/11",
        "POST,/api/vehicles/11/report",
        "GET,/api/bookings",
        "GET,/api/bookings/21",
        "GET,/api/bookings/21/details",
        "POST,/api/bookings",
        "PUT,/api/bookings/21",
        "PUT,/api/bookings/21/status",
        "GET,/api/bookingAssignments",
        "GET,/api/bookingAssignments/31",
        "PUT,/api/bookingAssignments/31",
        "GET,/api/bookingInspections",
        "POST,/api/bookingInspections",
        "PUT,/api/bookingInspections/1"
    })
    void nothingPrivateWorksWithoutLogin(String method, String path) throws Exception {
        mvc.perform(
                        request(HttpMethod.valueOf(method), path)
                                .contentType("application/json")
                                .content(PERSON))
                .andExpect(status().isUnauthorized());
        verifyNoInteractions(
                userService, vehicleService, bookingService, assignmentService, inspectionService);
    }

    @ParameterizedTest
    @CsvSource({
        "/api/users,403",
        "/api/users/1,200",
        "/api/users/2,403",
        "/api/users/5,200",
        "/api/users/9/manager-profile,403",
        "/api/vehicles,403",
        "/api/vehicles?customerId=1,200",
        "/api/vehicles?customerId=2,403",
        "/api/vehicles?customerId=1&customerId=2,403",
        "/api/vehicles/11,200",
        "/api/vehicles/12,403",
        "/api/bookings,403",
        "/api/bookings?customerId=1,200",
        "/api/bookings?customerId=2,403",
        "/api/bookings/21,200",
        "/api/bookings/22,403",
        "/api/bookingAssignments,403",
        "/api/bookingAssignments?bookingId=21,200",
        "/api/bookingAssignments?bookingId=22,403",
        "/api/bookingAssignments/31,403",
        "/api/bookingInspections?bookingId=21,200",
        "/api/bookingInspections?bookingId=22,403"
    })
    void customersReadOnlyTheirOwnRecords(String path, int expected) throws Exception {
        records();
        mvc.perform(get(path).with(user(CUSTOMER))).andExpect(status().is(expected));
    }

    @Test
    void customersCannotEditOthersOrCreateStaff() throws Exception {
        records();
        for (String path : new String[] {"/api/users/2", "/api/users/customer/2"})
            mvc.perform(
                            put(path)
                                    .with(user(CUSTOMER))
                                    .contentType("application/json")
                                    .content(PERSON))
                    .andExpect(status().isForbidden());
        mvc.perform(
                        put("/api/users/customer/1")
                                .with(user(CUSTOMER))
                                .contentType("application/json")
                                .content(PERSON))
                .andExpect(status().isOk());
        for (String role : new String[] {"manager", "technician"})
            mvc.perform(
                            post("/api/users/register/" + role)
                                    .with(user(CUSTOMER))
                                    .contentType("application/json")
                                    .content(PERSON))
                    .andExpect(status().isForbidden());
        String other = VEHICLE.replace("\"customerId\":1", "\"customerId\":2");
        mvc.perform(
                        post("/api/vehicles")
                                .with(user(CUSTOMER))
                                .contentType("application/json")
                                .content(VEHICLE))
                .andExpect(status().isCreated());
        mvc.perform(
                        post("/api/vehicles")
                                .with(user(CUSTOMER))
                                .contentType("application/json")
                                .content(other))
                .andExpect(status().isForbidden());
        mvc.perform(
                        put("/api/vehicles/11")
                                .with(user(CUSTOMER))
                                .contentType("application/json")
                                .content(other))
                .andExpect(status().isForbidden());
        mvc.perform(
                        post("/api/bookings")
                                .with(user(CUSTOMER))
                                .contentType("application/json")
                                .content(BOOKING.replace("\"customerId\":1", "\"customerId\":2")))
                .andExpect(status().isForbidden());
    }

    @Test
    void customersCannotSetPriceNotesOrProgress() throws Exception {
        records();
        BookingResponseDTO current = mock(BookingResponseDTO.class);
        when(current.getStatus()).thenReturn("requested");
        when(current.getManagerNotes()).thenReturn("staff note");
        when(bookingService.getBooking(21L)).thenReturn(current);

        mvc.perform(
                        post("/api/bookings")
                                .with(user(CUSTOMER))
                                .contentType("application/json")
                                .content(BOOKING.replace("}", ",\"status\":\"completed\"}")))
                .andExpect(status().isCreated());
        verify(bookingService)
                .createBookings(
                        argThat(
                                r ->
                                        "requested".equals(r.getStatus())
                                                && r.getManagerNotes() == null),
                        eq(true));

        for (String status : new String[] {"confirmed", "completed", "cancelled"})
            mvc.perform(
                            put("/api/bookings/21")
                                    .with(user(CUSTOMER))
                                    .contentType("application/json")
                                    .content(
                                            BOOKING.replace(
                                                    "}", ",\"status\":\"" + status + "\"}")))
                    .andExpect(status().isForbidden());
        mvc.perform(
                        put("/api/bookings/21")
                                .with(user(CUSTOMER))
                                .contentType("application/json")
                                .content(BOOKING))
                .andExpect(status().isOk());
        verify(bookingService)
                .updateBooking(
                        eq(21L),
                        argThat(
                                r ->
                                        r.getBookingPrice() == null
                                                && "staff note".equals(r.getManagerNotes())),
                        eq(true));
        // Customers cancel through the status endpoint, and can set no other status there.
        when(bookingService.updateStatus(any(), any(), any(), any()))
                .thenReturn(org.springframework.http.ResponseEntity.ok("ok"));
        mvc.perform(
                        put("/api/bookings/21/status")
                                .with(user(CUSTOMER))
                                .contentType("application/json")
                                .content("{\"status\":\"cancelled\",\"reason\":\"changed plans\"}"))
                .andExpect(status().isOk());
        mvc.perform(
                        put("/api/bookings/21/status")
                                .with(user(CUSTOMER))
                                .contentType("application/json")
                                .content("{\"status\":\"completed\"}"))
                .andExpect(status().isForbidden());
        mvc.perform(
                        put("/api/bookings/22/status")
                                .with(user(CUSTOMER))
                                .contentType("application/json")
                                .content("{\"status\":\"cancelled\",\"reason\":\"x\"}"))
                .andExpect(status().isForbidden());
    }

    @ParameterizedTest
    @CsvSource({
        "GET,/api/users,403",
        "GET,/api/users/1,200",
        "GET,/api/vehicles/12,200",
        "GET,/api/bookings/22/details,200",
        "GET,/api/bookingAssignments/technician/3,200",
        "PUT,/api/bookingAssignments/31,200",
        "PUT,/api/bookingAssignments/32,403",
        "PUT,/api/users/technician/1,403",
        "PUT,/api/users/manager/9,403"
    })
    void techniciansSeeWorkshopDataAndEditOnlyTheirJobs(String method, String path, int expected)
            throws Exception {
        records();
        mvc.perform(
                        request(HttpMethod.valueOf(method), path)
                                .with(user(TECHNICIAN))
                                .contentType("application/json")
                                .content(
                                        "{\"bookingId\":21,\"technicianProfileId\":3,"
                                                + "\"assignedByManagerId\":4,\"status\":\"accepted\"}"))
                .andExpect(status().is(expected));
    }

    @Test
    void managersReachEverything() throws Exception {
        for (String path :
                new String[] {
                    "/api/users",
                    "/api/users/2",
                    "/api/vehicles",
                    "/api/bookings",
                    "/api/bookings/22",
                    "/api/bookingAssignments"
                }) mvc.perform(get(path).with(user(MANAGER))).andExpect(status().isOk());
        mvc.perform(
                        post("/api/users/register/manager")
                                .with(user(MANAGER))
                                .contentType("application/json")
                                .content(
                                        PERSON.replace(
                                                "}",
                                                ",\"password\":\"Password@123\","
                                                        + "\"employeeCode\":\"M1\"}")))
                .andExpect(status().isCreated());
    }

    @Test
    void directCustomerRegistrationRequiresLogin() throws Exception {
        mvc.perform(
                        post("/api/users/register/customer")
                                .contentType("application/json")
                                .content(PERSON.replace("}", ",\"password\":\"Password@123\"}")))
                .andExpect(status().isUnauthorized());
    }
}
