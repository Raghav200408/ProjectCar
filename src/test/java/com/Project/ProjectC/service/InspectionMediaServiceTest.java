package com.Project.ProjectC.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import com.Project.ProjectC.entity.*;
import com.Project.ProjectC.model.InspectionMediaDTO;
import com.Project.ProjectC.model.MediaUploadSignatureDTO;
import com.Project.ProjectC.model.RegisterMediaRequestDTO;
import com.Project.ProjectC.repository.*;
import com.Project.ProjectC.service.InspectionMediaService.Actor;
import com.cloudinary.Api;
import com.cloudinary.Cloudinary;
import com.cloudinary.Uploader;
import com.cloudinary.api.ApiResponse;
import com.cloudinary.api.exceptions.NotFound;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

@ExtendWith(MockitoExtension.class)
class InspectionMediaServiceTest {
    @Mock BookingInspectionMediaRepository media;
    @Mock BookingRepository bookings;
    @Mock BookingAssignmentRepository assignments;
    @Mock TechnicianProfileRepository technicians;
    @Mock InspectionChecklistItemRepository checklistItems;
    @Mock Api api;
    @Mock Uploader uploader;

    Cloudinary cloudinary;
    InspectionMediaService service;

    static final Actor RAVI = new Actor(21L, "technician");
    static final String SECRET = "test-secret";
    TechnicianProfile ravi;
    Booking booking;
    InspectionChecklistItem item;

    @BeforeEach
    void setUp() {
        cloudinary = spy(new Cloudinary(Map.of("cloud_name", "demo", "api_key", "123", "api_secret", SECRET, "secure", true, "analytics", false)));
        lenient().doReturn(api).when(cloudinary).api();
        lenient().doReturn(uploader).when(cloudinary).uploader();
        service = new InspectionMediaService(cloudinary, media, bookings, assignments, technicians, checklistItems);
        service.clock = Clock.fixed(Instant.parse("2026-12-03T06:00:00Z"), ZoneOffset.UTC);

        User user = new User(); user.setId(21L); user.setFirstName("Ravi"); user.setLastName("Teja");
        ravi = new TechnicianProfile(); ravi.setId(7L); ravi.setUser(user);
        User customer = new User(); customer.setId(40L);
        booking = new Booking(); booking.setId(50L); booking.setStatus("in_progress"); booking.setCustomer(customer);
        item = new InspectionChecklistItem(); item.setId(9L); item.setCheckName("Brake noise");
        lenient().when(technicians.findByUser_Id(21L)).thenReturn(Optional.of(ravi));
        lenient().when(bookings.findById(50L)).thenReturn(Optional.of(booking));
        lenient().when(checklistItems.findById(9L)).thenReturn(Optional.of(item));
    }

    private void assigned(boolean value) {
        when(assignments.existsByBooking_IdAndTechnicianProfile_IdAndStatusNotIn(eq(50L), eq(7L), anyCollection()))
                .thenReturn(value);
    }

    private static String sha1(String text) throws Exception {
        byte[] digest = MessageDigest.getInstance("SHA-1").digest(text.getBytes(StandardCharsets.UTF_8));
        StringBuilder hex = new StringBuilder();
        for (byte b : digest) hex.append(String.format("%02x", b));
        return hex.toString();
    }

    @Test
    void signsUploadForAssignedTechnician() throws Exception {
        assigned(true);
        MediaUploadSignatureDTO result = service.signUpload(50L, 9L, RAVI);

        assertTrue(result.publicId().matches("autocare/inspections/50/[0-9a-f]{32}"));
        assertEquals("https://api.cloudinary.com/v1_1/demo/video/upload", result.uploadUrl());
        assertEquals("authenticated", result.type());
        long expectedTime = Instant.parse("2026-12-03T06:00:00Z").getEpochSecond();
        assertEquals(expectedTime, result.timestamp());
        // Cloudinary rule: SHA-1 of the sorted params joined with &, plus the secret.
        String expected = sha1("public_id=" + result.publicId() + "&timestamp=" + expectedTime + "&type=authenticated" + SECRET);
        assertEquals(expected, result.signature());
    }

    @Test
    void refusesTechnicianWhoIsNotAssigned() {
        assigned(false);
        ResponseStatusException error = assertThrows(ResponseStatusException.class, () -> service.signUpload(50L, 9L, RAVI));
        assertEquals(HttpStatus.FORBIDDEN, error.getStatusCode());
    }

    @Test
    void refusesFourthVideoOnOneItem() {
        assigned(true);
        when(media.countByBooking_IdAndChecklistItem_IdAndDeletedAtIsNull(50L, 9L)).thenReturn(3L);
        assertThrows(ResponseStatusException.class, () -> service.signUpload(50L, 9L, RAVI));
    }

    @Test
    void answers503WhenCloudinaryIsNotSetUp() {
        Cloudinary empty = new Cloudinary(Map.of("cloud_name", "", "api_key", "", "api_secret", ""));
        InspectionMediaService off = new InspectionMediaService(empty, media, bookings, assignments, technicians, checklistItems);
        ResponseStatusException error = assertThrows(ResponseStatusException.class, () -> off.signUpload(50L, 9L, RAVI));
        assertEquals(HttpStatus.SERVICE_UNAVAILABLE, error.getStatusCode());
    }

    @Test
    void registerRefusesUploadOfAnotherBooking() {
        assigned(true);
        assertThrows(ResponseStatusException.class, () -> service.register(50L,
                new RegisterMediaRequestDTO(9L, "autocare/inspections/51/0123456789abcdef0123456789abcdef"), RAVI));
        verifyNoInteractions(api);
    }

    @Test
    void registerReadsSizeFromCloudinaryAndDeletesTooBigFile() throws Exception {
        assigned(true);
        String id = "autocare/inspections/50/0123456789abcdef0123456789abcdef";
        ApiResponse response = mock(ApiResponse.class);
        when(response.get("bytes")).thenReturn(80_000_000L);
        when(response.get("duration")).thenReturn(20.0);
        when(api.resource(eq(id), anyMap())).thenReturn(response);
        when(uploader.destroy(eq(id), anyMap())).thenReturn(Map.of("result", "ok"));

        assertThrows(ResponseStatusException.class, () -> service.register(50L, new RegisterMediaRequestDTO(9L, id), RAVI));
        verify(uploader).destroy(eq(id), anyMap());
        verify(media, never()).saveAndFlush(any());
    }

    @Test
    void registerRefusesWhenCloudinaryHasNoFile() throws Exception {
        assigned(true);
        String id = "autocare/inspections/50/0123456789abcdef0123456789abcdef";
        when(api.resource(eq(id), anyMap())).thenThrow(new NotFound("missing"));
        assertThrows(ResponseStatusException.class, () -> service.register(50L, new RegisterMediaRequestDTO(9L, id), RAVI));
    }

    @Test
    void registerSavesAndReturnsSignedLinks() throws Exception {
        assigned(true);
        String id = "autocare/inspections/50/0123456789abcdef0123456789abcdef";
        ApiResponse response = mock(ApiResponse.class);
        when(response.get("bytes")).thenReturn(7_000_000);
        when(response.get("duration")).thenReturn(22.4);
        when(response.get("version")).thenReturn(1796364001L);
        when(response.get("format")).thenReturn("webm");
        when(api.resource(eq(id), anyMap())).thenReturn(response);
        when(bookings.getReferenceById(50L)).thenReturn(booking);
        when(media.saveAndFlush(any())).thenAnswer(call -> {
            BookingInspectionMedia saved = call.getArgument(0);
            saved.setId(3L);
            return saved;
        });

        InspectionMediaDTO result = service.register(50L, new RegisterMediaRequestDTO(9L, id), RAVI);

        assertEquals(7_000_000L, result.sizeBytes());
        assertEquals(22.4, result.durationSeconds());
        assertEquals("Ravi Teja", result.technicianName());
        assertTrue(result.videoUrl().startsWith("https://res.cloudinary.com/demo/video/authenticated/s--"), result.videoUrl());
        assertTrue(result.videoUrl().endsWith("/v1796364001/" + id + ".mp4"), result.videoUrl());
        assertTrue(result.posterUrl().contains("so_0") && result.posterUrl().endsWith(".jpg"), result.posterUrl());
    }

    @Test
    void customerSeesOnlyOwnBooking() {
        assertThrows(ResponseStatusException.class, () -> service.list(50L, new Actor(99L, "customer")));
        when(media.findByBooking_IdAndDeletedAtIsNullOrderByCreatedAtAsc(50L)).thenReturn(List.of());
        assertEquals(List.of(), service.list(50L, new Actor(40L, "customer")));
    }

    @Test
    void onlyUploaderOrManagerCanDelete() throws Exception {
        BookingInspectionMedia clip = new BookingInspectionMedia();
        clip.setId(3L); clip.setBooking(booking); clip.setTechnicianProfile(ravi); clip.setPublicId("p");
        when(media.findById(3L)).thenReturn(Optional.of(clip));

        User otherUser = new User(); otherUser.setId(22L);
        TechnicianProfile other = new TechnicianProfile(); other.setId(8L); other.setUser(otherUser);
        when(technicians.findByUser_Id(22L)).thenReturn(Optional.of(other));
        assertThrows(ResponseStatusException.class, () -> service.delete(3L, new Actor(22L, "technician")));

        when(uploader.destroy(eq("p"), anyMap())).thenReturn(Map.of("result", "ok"));
        service.delete(3L, RAVI);
        assertNotNull(clip.getDeletedAt());
        assertNotNull(clip.getDestroyedAt());
    }
}
