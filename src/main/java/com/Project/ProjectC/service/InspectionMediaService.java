package com.Project.ProjectC.service;

import com.Project.ProjectC.entity.Booking;
import com.Project.ProjectC.entity.BookingInspectionMedia;
import com.Project.ProjectC.entity.InspectionChecklistItem;
import com.Project.ProjectC.entity.TechnicianProfile;
import com.Project.ProjectC.model.InspectionMediaDTO;
import com.Project.ProjectC.model.MediaUploadSignatureDTO;
import com.Project.ProjectC.model.RegisterMediaRequestDTO;
import com.Project.ProjectC.repository.BookingAssignmentRepository;
import com.Project.ProjectC.repository.BookingInspectionMediaRepository;
import com.Project.ProjectC.repository.BookingRepository;
import com.Project.ProjectC.repository.InspectionChecklistItemRepository;
import com.Project.ProjectC.repository.TechnicianProfileRepository;
import com.cloudinary.Cloudinary;
import com.cloudinary.Transformation;
import com.cloudinary.api.exceptions.NotFound;
import java.time.Clock;
import java.time.OffsetDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

/**
 * Inspection videos in Cloudinary.
 *
 * <p>Flow: (1) the assigned technician asks for an upload signature; (2) the browser uploads the file
 * straight to Cloudinary, so the video never passes through this server; (3) the browser registers the
 * upload; we read size, length and format from Cloudinary's Admin API (not from the browser) and save a row.
 * Files use type "authenticated": they can only be opened with a signed link, and we give signed links only
 * to the manager, the booking's technicians and the booking's customer.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class InspectionMediaService {
    static final String TYPE = "authenticated";
    static final String RESOURCE_TYPE = "video";
    private static final List<String> ENDED_ASSIGNMENTS = List.of("cancelled", "rejected");
    private static final Pattern UUID_PART = Pattern.compile("[0-9a-f]{32}");

    private final Cloudinary cloudinary;
    private final BookingInspectionMediaRepository media;
    private final BookingRepository bookings;
    private final BookingAssignmentRepository assignments;
    private final TechnicianProfileRepository technicians;
    private final InspectionChecklistItemRepository checklistItems;

    @Value("${app.media.folder:autocare/inspections}")
    String folder = "autocare/inspections";

    @Value("${app.media.max-video-bytes:52428800}")
    long maxBytes = 52_428_800L;

    @Value("${app.media.max-video-seconds:60}")
    int maxSeconds = 60;

    @Value("${app.media.max-videos-per-item:3}")
    int maxPerItem = 3;

    /** Replaced in tests. */
    Clock clock = Clock.systemUTC();

    /** Who is asking. role is the lower-case role name: manager, technician or customer. */
    public record Actor(Long userId, String role) {
        boolean is(String name) {
            return name.equals(role);
        }
    }

    // ---- upload ----

    @Transactional(readOnly = true)
    public MediaUploadSignatureDTO signUpload(Long bookingId, Long checklistItemId, Actor actor) {
        requireConfigured();
        TechnicianProfile technician = assignedTechnician(bookingId, actor);
        item(checklistItemId);
        checkItemLimit(bookingId, checklistItemId);

        long timestamp = clock.instant().getEpochSecond();
        String publicId = prefix(bookingId) + UUID.randomUUID().toString().replace("-", "");
        Map<String, Object> params = new HashMap<>();
        params.put("public_id", publicId);
        params.put("timestamp", timestamp);
        params.put("type", TYPE);
        String signature = cloudinary.apiSignRequest(
                params, cloudinary.config.apiSecret, cloudinary.config.signatureVersion);
        log.debug("Signed video upload {} for technician {}", publicId, technician.getId());
        return new MediaUploadSignatureDTO(
                "https://api.cloudinary.com/v1_1/" + cloudinary.config.cloudName + "/" + RESOURCE_TYPE + "/upload",
                cloudinary.config.apiKey,
                timestamp,
                signature,
                publicId,
                TYPE,
                maxBytes,
                maxSeconds);
    }

    @Transactional
    public InspectionMediaDTO register(Long bookingId, RegisterMediaRequestDTO request, Actor actor) {
        requireConfigured();
        TechnicianProfile technician = assignedTechnician(bookingId, actor);
        InspectionChecklistItem item = item(request.checklistItemId());
        String publicId = request.publicId().trim();
        String prefix = prefix(bookingId);
        if (!publicId.startsWith(prefix) || !UUID_PART.matcher(publicId.substring(prefix.length())).matches()) {
            throw badRequest("This upload does not belong to this booking.");
        }
        if (media.existsByPublicId(publicId)) throw badRequest("This video is already saved.");
        checkItemLimit(bookingId, item.getId());

        Map<?, ?> resource;
        try {
            resource = cloudinary.api().resource(publicId, Map.of("resource_type", RESOURCE_TYPE, "type", TYPE));
        } catch (NotFound notFound) {
            throw badRequest("The upload was not found in Cloudinary. Upload the video again.");
        } catch (Exception failure) {
            log.warn("Cloudinary lookup failed for {}", publicId, failure);
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Cloudinary did not answer. Try again.");
        }
        long bytes = number(resource.get("bytes")).longValue();
        Number duration = number(resource.get("duration"));
        String problem = bytes > maxBytes
                ? "The video is larger than " + (maxBytes / 1_048_576) + " MB."
                : duration != null && duration.doubleValue() > maxSeconds + 1
                        ? "The video is longer than " + maxSeconds + " seconds."
                        : null;
        if (problem != null) {
            destroyQuietly(publicId);
            throw badRequest(problem + " Record a shorter clip.");
        }

        BookingInspectionMedia saved = new BookingInspectionMedia();
        saved.setBooking(bookings.getReferenceById(bookingId));
        saved.setChecklistItem(item);
        saved.setTechnicianProfile(technician);
        saved.setPublicId(publicId);
        saved.setResourceVersion(String.valueOf(number(resource.get("version"))));
        saved.setFormat(resource.get("format") == null ? null : String.valueOf(resource.get("format")));
        saved.setSizeBytes(bytes);
        saved.setDurationSeconds(duration == null ? null : duration.doubleValue());
        return toDto(media.saveAndFlush(saved), bookingId);
    }

    // ---- read ----

    @Transactional(readOnly = true)
    public List<InspectionMediaDTO> list(Long bookingId, Actor actor) {
        requireConfigured();
        Booking booking = bookings.findById(bookingId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Booking not found."));
        if (!canView(booking, actor)) throw forbidden();
        return media.findByBooking_IdAndDeletedAtIsNullOrderByCreatedAtAsc(bookingId).stream()
                .map(clip -> toDto(clip, bookingId))
                .toList();
    }

    // ---- delete ----

    @Transactional
    public void delete(Long mediaId, Actor actor) {
        BookingInspectionMedia clip = media.findById(mediaId)
                .filter(found -> found.getDeletedAt() == null)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Video not found."));
        boolean allowed = actor.is("manager");
        if (!allowed && actor.is("technician")) {
            TechnicianProfile technician = technicians.findByUser_Id(actor.userId()).orElse(null);
            allowed = technician != null
                    && technician.getId().equals(clip.getTechnicianProfile().getId())
                    && !"completed".equals(clip.getBooking().getStatus());
        }
        if (!allowed) throw forbidden();
        clip.setDeletedAt(OffsetDateTime.now(clock));
        if (destroyQuietly(clip.getPublicId())) clip.setDestroyedAt(OffsetDateTime.now(clock));
        media.save(clip);
    }

    /** Nightly: retry Cloudinary deletes that failed before (for example a network error). */
    @Scheduled(cron = "0 30 2 * * *", zone = "Asia/Kolkata")
    @Transactional
    public void retryPendingDeletes() {
        if (!configured()) return;
        for (BookingInspectionMedia clip : media.findTop100ByDeletedAtIsNotNullAndDestroyedAtIsNull()) {
            if (destroyQuietly(clip.getPublicId())) {
                clip.setDestroyedAt(OffsetDateTime.now(clock));
                media.save(clip);
            }
        }
    }

    // ---- helpers ----

    boolean configured() {
        return !blank(cloudinary.config.cloudName) && !blank(cloudinary.config.apiKey) && !blank(cloudinary.config.apiSecret);
    }

    private void requireConfigured() {
        if (!configured()) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                    "Video upload is not set up. Ask the administrator to add the Cloudinary settings.");
        }
    }

    private String prefix(Long bookingId) {
        return folder + "/" + bookingId + "/";
    }

    private TechnicianProfile assignedTechnician(Long bookingId, Actor actor) {
        if (!actor.is("technician")) throw forbidden();
        TechnicianProfile technician = technicians.findByUser_Id(actor.userId()).orElseThrow(this::forbidden);
        if (!assignments.existsByBooking_IdAndTechnicianProfile_IdAndStatusNotIn(
                bookingId, technician.getId(), ENDED_ASSIGNMENTS)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You are not assigned to this booking.");
        }
        Booking booking = bookings.findById(bookingId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Booking not found."));
        if (List.of("completed", "cancelled", "rejected").contains(booking.getStatus())) {
            throw badRequest("Videos cannot be added to a " + booking.getStatus() + " booking.");
        }
        return technician;
    }

    private boolean canView(Booking booking, Actor actor) {
        if (actor.is("manager")) return true;
        if (actor.is("customer")) {
            return booking.getCustomer() != null && booking.getCustomer().getId().equals(actor.userId());
        }
        if (actor.is("technician")) {
            return technicians.findByUser_Id(actor.userId())
                    .map(technician -> assignments.existsByBooking_IdAndTechnicianProfile_Id(booking.getId(), technician.getId()))
                    .orElse(false);
        }
        return false;
    }

    private InspectionChecklistItem item(Long id) {
        return checklistItems.findById(id).orElseThrow(() -> badRequest("Checklist item not found."));
    }

    private void checkItemLimit(Long bookingId, Long checklistItemId) {
        if (media.countByBooking_IdAndChecklistItem_IdAndDeletedAtIsNull(bookingId, checklistItemId) >= maxPerItem) {
            throw badRequest("This item already has " + maxPerItem + " videos. Delete one first.");
        }
    }

    private InspectionMediaDTO toDto(BookingInspectionMedia clip, Long bookingId) {
        TechnicianProfile technician = clip.getTechnicianProfile();
        String name = technician.getUser() == null ? null
                : Stream.of(technician.getUser().getFirstName(), technician.getUser().getLastName())
                        .filter(part -> part != null && !part.isBlank())
                        .collect(Collectors.joining(" "));
        return new InspectionMediaDTO(
                clip.getId(),
                bookingId,
                clip.getChecklistItem().getId(),
                clip.getChecklistItem().getCheckName(),
                clip.getKind(),
                clip.getDurationSeconds(),
                clip.getSizeBytes(),
                // MP4 for every phone: Cloudinary converts a WebM upload when this link is first opened.
                signedUrl(clip, "mp4", null),
                signedUrl(clip, "jpg", new Transformation().startOffset("0")),
                technician.getId(),
                name,
                clip.getCreatedAt());
    }

    private String signedUrl(BookingInspectionMedia clip, String format, Transformation transformation) {
        var url = cloudinary.url()
                .secure(true)
                .resourceType(RESOURCE_TYPE)
                .type(TYPE)
                .signed(true)
                .version(clip.getResourceVersion())
                .format(format);
        if (transformation != null) url = url.transformation(transformation);
        return url.generate(clip.getPublicId());
    }

    private boolean destroyQuietly(String publicId) {
        try {
            Map<?, ?> result = cloudinary.uploader().destroy(publicId,
                    Map.of("resource_type", RESOURCE_TYPE, "type", TYPE, "invalidate", true));
            Object status = result == null ? null : result.get("result");
            return "ok".equals(status) || "not found".equals(status);
        } catch (Exception failure) {
            log.warn("Cloudinary delete failed for {}; the nightly job will try again", publicId, failure);
            return false;
        }
    }

    private static Number number(Object value) {
        if (value instanceof Number number) return number;
        if (value == null) return null;
        try {
            return Double.valueOf(String.valueOf(value));
        } catch (NumberFormatException ignored) {
            return null;
        }
    }

    private static boolean blank(String value) {
        return value == null || value.isBlank();
    }

    private ResponseStatusException forbidden() {
        return new ResponseStatusException(HttpStatus.FORBIDDEN, "You cannot open videos for this booking.");
    }

    private static ResponseStatusException badRequest(String message) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, message);
    }
}
