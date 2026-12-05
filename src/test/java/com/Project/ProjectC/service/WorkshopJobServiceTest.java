package com.Project.ProjectC.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import com.Project.ProjectC.entity.*;
import com.Project.ProjectC.repository.*;
import com.Project.ProjectC.model.CreateWorkshopJobRequestDTO;
import com.Project.ProjectC.model.QualityReviewRequestDTO;
import java.util.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.*;
import org.springframework.web.server.ResponseStatusException;

@ExtendWith(MockitoExtension.class)
class WorkshopJobServiceTest {
    @Mock WorkshopJobRepository jobs;
    @Mock BookingAssignmentRepository assignments;
    @Mock BookingRepository bookings;
    @Mock WorkshopJobEventRepository events;
    @InjectMocks WorkshopJobService service;

    private WorkshopJob reviewJob() {
        Booking booking = eligible(); booking.setStatus("in_progress");
        WorkshopJob job = new WorkshopJob(); job.setId(1L); job.setBooking(booking);
        job.setStage("quality_check"); job.setVersion(2L);
        when(jobs.findDetailedById(1L)).thenReturn(Optional.of(job));
        when(bookings.findForUpdate(12L)).thenReturn(Optional.of(booking));
        when(jobs.findForUpdate(1L)).thenReturn(Optional.of(job));
        return job;
    }
    private QualityReviewRequestDTO reviewRequest(String decision) {
        var request = new QualityReviewRequestDTO(); request.setDecision(decision); request.setVersion(2L); return request;
    }
    @Test void approvesQualityAndRecordsActorWithoutCompletingBooking() {
        WorkshopJob job = reviewJob();
        when(assignments.findByBooking_IdInAndStatusIn(anyCollection(), anyCollection())).thenReturn(List.of());
        service.reviewQuality(1L, reviewRequest("approve"), 7L, "manager@example.com");
        assertEquals("ready_for_pickup", job.getStage()); assertNotNull(job.getStageEnteredAt());
        assertEquals("in_progress", job.getBooking().getStatus());
        verify(events).save(argThat(event -> "quality_approved".equals(event.getType())
                && "quality_check".equals(event.getPreviousStage()) && event.getActorUserId().equals(7L)));
    }
    @Test void reworkRequiresReason() {
        reviewJob();
        assertThrows(ResponseStatusException.class, () -> service.reviewQuality(1L, reviewRequest("rework"), 7L, "manager"));
        verify(jobs, never()).saveAndFlush(any()); verifyNoInteractions(events);
    }
    @Test void reworkRecordsReasonAndMovesBackToRepair() {
        WorkshopJob job = reviewJob();
        when(assignments.findByBooking_IdInAndStatusIn(anyCollection(), anyCollection())).thenReturn(List.of());
        var request = reviewRequest("rework"); request.setReason(" Check brake noise ");
        service.reviewQuality(1L, request, 7L, "manager");
        assertEquals("repair_in_progress", job.getStage());
        verify(events).save(argThat(event -> "returned_for_rework".equals(event.getType()) && "Check brake noise".equals(event.getNotes())));
    }
    @Test void staleReviewIsRejected() {
        reviewJob(); var request = reviewRequest("approve"); request.setVersion(1L);
        var error = assertThrows(ResponseStatusException.class, () -> service.reviewQuality(1L, request, 7L, "manager"));
        assertEquals(409, error.getStatusCode().value()); verifyNoInteractions(events);
    }
    @Test void wrongStageCannotBeReviewed() {
        reviewJob().setStage("checked_in");
        assertThrows(ResponseStatusException.class, () -> service.reviewQuality(1L, reviewRequest("approve"), 7L, "manager"));
        verifyNoInteractions(events);
    }

    @Test void missingJobDetailsReturnsNotFound() {
        when(jobs.findDetailedById(99L)).thenReturn(Optional.empty());
        var failure = assertThrows(ResponseStatusException.class, () -> service.details(99L));
        assertEquals(404, failure.getStatusCode().value());
        verifyNoInteractions(assignments);
    }

    @Test void activityReturnsRecordedActorAndStage() {
        when(jobs.existsById(1L)).thenReturn(true);
        WorkshopJobEvent event = new WorkshopJobEvent();
        event.setType("created"); event.setNewStage("checked_in"); event.setActorUserId(7L);
        event.setActorName("manager@example.com");
        when(events.findByJob_Id(eq(1L), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(event)));
        var result = service.events(1L, 0, 20);
        assertEquals(7L, result.getContent().get(0).actorUserId());
        assertEquals("checked_in", result.getContent().get(0).newStage());
        assertEquals("manager@example.com", result.getContent().get(0).actorName());
    }

    private Booking eligible() {
        Booking booking = new Booking(); booking.setId(12L); booking.setStatus("confirmed");
        User customer = new User(); customer.setFirstName("Arun"); customer.setStatus("active"); booking.setCustomer(customer);
        Vehicle vehicle = new Vehicle(); vehicle.setMake("BMW"); vehicle.setModel("320d"); vehicle.setStatus("active"); booking.setVehicle(vehicle);
        ServiceCatalog catalog = new ServiceCatalog(); catalog.setName("Basic Service"); booking.setServiceCatalog(catalog);
        return booking;
    }
    private CreateWorkshopJobRequestDTO createRequest() {
        var request = new CreateWorkshopJobRequestDTO(); request.setBookingId(12L); request.setNotes(" Arrived "); return request;
    }
    @Test void createsCheckedInJobWithoutChangingBookingStatus() {
        Booking booking = eligible();
        when(bookings.findForUpdate(12L)).thenReturn(Optional.of(booking));
        when(jobs.saveAndFlush(any())).thenAnswer(call -> call.getArgument(0));
        when(assignments.findByBooking_IdInAndStatusIn(anyCollection(), anyCollection())).thenReturn(List.of());
        var response = service.create(createRequest(), 1L, "manager@example.com");
        assertEquals("checked_in", response.getStage()); assertEquals("active", response.getStatus());
        assertEquals("confirmed", booking.getStatus()); assertEquals("BMW 320d", response.getVehicleName());
        verify(jobs).saveAndFlush(argThat(job -> "Arrived".equals(job.getNotes()) && job.getBooking() == booking));
        verify(events).save(argThat(event -> "created".equals(event.getType()) && "checked_in".equals(event.getNewStage()) && event.getActorUserId().equals(1L)));
    }
    @Test void rejectsDuplicateCheckIn() {
        when(bookings.findForUpdate(12L)).thenReturn(Optional.of(eligible()));
        when(jobs.existsByBooking_Id(12L)).thenReturn(true);
        var failure = assertThrows(ResponseStatusException.class, () -> service.create(createRequest(), 1L, "manager@example.com"));
        assertEquals(409, failure.getStatusCode().value()); verify(jobs, never()).saveAndFlush(any());
    }
    @Test void rejectsUnconfirmedBooking() {
        Booking booking = eligible(); booking.setStatus("requested");
        when(bookings.findForUpdate(12L)).thenReturn(Optional.of(booking));
        assertThrows(ResponseStatusException.class, () -> service.create(createRequest(), 1L, "manager@example.com"));
        verify(jobs, never()).saveAndFlush(any());
    }

    @Test void rejectsInvalidStageAndPagination() {
        assertThrows(ResponseStatusException.class, () -> service.list("completed", 0, 10));
        assertThrows(ResponseStatusException.class, () -> service.list("checked_in", -1, 10));
        assertThrows(ResponseStatusException.class, () -> service.list("checked_in", 0, 101));
        verifyNoInteractions(jobs, assignments);
    }

    @Test void emptyBoardKeepsAllFiveColumnsWithoutAssignmentLookups() {
        when(jobs.findByStageAndStatus(anyString(), eq("active"), any(Pageable.class)))
                .thenAnswer(call -> Page.empty(call.getArgument(2)));
        var board = service.board(10);
        assertEquals(WorkshopJobService.STAGES, board.stream().map(WorkshopJobService.Column::stage).toList());
        assertTrue(board.stream().allMatch(column -> column.jobs().getTotalElements() == 0));
        verifyNoInteractions(assignments);
    }

    @Test void cardIncludesRelatedRecordsAndTotalBeyondFirstPage() {
        User customer = new User(); customer.setFirstName("Arun"); customer.setLastName("Kumar");
        Vehicle vehicle = new Vehicle(); vehicle.setMake("BMW"); vehicle.setModel("320d");
        ServiceCatalog catalog = new ServiceCatalog(); catalog.setName("Basic Service");
        Booking booking = new Booking(); booking.setId(12L); booking.setCustomer(customer);
        booking.setVehicle(vehicle); booking.setServiceCatalog(catalog);
        WorkshopJob job = new WorkshopJob(); job.setId(1L); job.setBooking(booking); job.setReference("JOB-001");
        when(jobs.findByStageAndStatus(eq("checked_in"), eq("active"), any(Pageable.class)))
                .thenAnswer(call -> new PageImpl<>(List.of(job), call.getArgument(2), 15));
        when(assignments.findByBooking_IdInAndStatusIn(anyCollection(), anyCollection())).thenReturn(List.of());
        var page = service.list("checked_in", 0, 1);
        assertEquals(15, page.getTotalElements());
        assertFalse(page.isLast());
        assertEquals("Arun Kumar", page.getContent().get(0).getCustomerName());
        assertEquals("BMW 320d", page.getContent().get(0).getVehicleName());
        assertEquals("Basic Service", page.getContent().get(0).getServiceName());
        assertTrue(page.getContent().get(0).getTechnicians().isEmpty());
    }
}
