package com.Project.ProjectC.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import com.Project.ProjectC.entity.Booking;
import com.Project.ProjectC.entity.BookingAssignment;
import com.Project.ProjectC.entity.ManagerProfile;
import com.Project.ProjectC.entity.TechnicianProfile;
import com.Project.ProjectC.entity.User;
import com.Project.ProjectC.model.BookingAssignmentRequestDTO;
import com.Project.ProjectC.repository.BookingAssignmentRepository;
import com.Project.ProjectC.repository.BookingRepository;
import com.Project.ProjectC.repository.ManagerProfileRepository;
import com.Project.ProjectC.repository.TechnicianProfileRepository;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

@ExtendWith(MockitoExtension.class)
class BookingAssignmentServiceTest {
    @Mock BookingAssignmentRepository assignments;
    @Mock BookingRepository bookings;
    @Mock TechnicianProfileRepository technicians;
    @Mock ManagerProfileRepository managers;
    @Mock NotificationService notifications;
    @InjectMocks BookingAssignmentService service;

    private final Booking booking = new Booking();
    private final BookingAssignment job = new BookingAssignment();
    private final BookingAssignmentRequestDTO request = new BookingAssignmentRequestDTO();

    @BeforeEach
    void setUp() {
        booking.setId(1L);
        booking.setStatus("in_progress");
        TechnicianProfile technician = new TechnicianProfile();
        technician.setId(2L);
        technician.setUser(new User());
        ManagerProfile manager = new ManagerProfile();
        manager.setId(3L);
        manager.setUser(new User());
        job.setId(4L);
        job.setBooking(booking);
        job.setTechnicianProfile(technician);
        job.setAssignedByManager(manager);
        job.setStatus("in_progress");
        request.setBookingId(1L);
        request.setTechnicianProfileId(2L);
        request.setAssignedByManagerId(3L);
        request.setStatus("paused");
        request.setPauseReason("  Waiting for approval  ");
        when(assignments.findForUpdate(4L)).thenReturn(Optional.of(job));
    }

    private void assertRejected(String reason) {
        var error =
                assertThrows(
                        ResponseStatusException.class, () -> service.updateAssignment(4L, request));
        assertThat(error.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(error.getReason()).contains(reason);
        verify(assignments, never()).saveAndFlush(any());
        verifyNoInteractions(notifications);
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   "})
    void pauseRequiresMeaningfulReason(String reason) {
        request.setPauseReason(reason);
        assertRejected("reason");
    }

    @Test
    void readyForPickupCannotBePaused() {
        booking.setStatus("ready_for_pickup");
        assertRejected("ready for pickup");
    }

    @Test
    void updateCannotReassignTechnician() {
        request.setTechnicianProfileId(99L);
        assertRejected("Assigned technician");
    }

    @Test
    void technicianCannotStartTwoJobs() {
        job.setStatus("accepted");
        request.setStatus("in_progress");
        BookingAssignment other = new BookingAssignment();
        other.setId(5L);
        other.setStatus("in_progress");
        when(assignments.findByTechnicianProfile_Id(2L))
                .thenReturn(Optional.of(List.of(job, other)));
        assertRejected("current job");
    }

    @Test
    void repeatedPauseNotifiesManagersOnlyOnce() {
        when(assignments.saveAndFlush(job)).thenReturn(job);
        service.updateAssignment(4L, request);
        service.updateAssignment(4L, request);
        assertThat(job.getStatus()).isEqualTo("paused");
        assertThat(booking.getStatus()).isEqualTo("paused");
        assertThat(booking.getPauseReason()).isEqualTo("Waiting for approval");
        verify(notifications)
                .notifyManagers(
                        eq(booking),
                        eq("job_paused"),
                        anyString(),
                        contains("Waiting for approval"));
    }

    @Test
    void completingLastAssignmentClosesBooking() {
        request.setStatus("completed");
        when(assignments.findAllForUpdateByBookingId(1L)).thenReturn(List.of(job));
        when(assignments.saveAndFlush(job)).thenReturn(job);
        service.updateAssignment(4L, request);
        assertThat(booking.getStatus()).isEqualTo("completed");
        assertThat(booking.getCompletedAt()).isNotNull();
        assertThat(job.getCompletedAt()).isAfterOrEqualTo(job.getStartedAt());
    }
}
