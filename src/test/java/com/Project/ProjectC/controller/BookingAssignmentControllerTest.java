package com.Project.ProjectC.controller;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.Project.ProjectC.service.BookingAssignmentService;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

class BookingAssignmentControllerTest {
    private final BookingAssignmentService service = mock(BookingAssignmentService.class);
    private final MockMvc mvc =
            MockMvcBuilders.standaloneSetup(new BookingAssignmentController(service)).build();

    @ParameterizedTest
    @ValueSource(strings = {"unknown", "ready_for_pickup", "IN_PROGRESS"})
    void rejectsInvalidAssignmentStatusesBeforeCallingService(String statusValue) throws Exception {
        mvc.perform(
                        put("/api/bookingAssignments/4")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(
                                        """
                {"bookingId":1,"technicianProfileId":2,"assignedByManagerId":3,"status":"%s"}
                """
                                                .formatted(statusValue)))
                .andExpect(status().isBadRequest());
        verifyNoInteractions(service);
    }
}
