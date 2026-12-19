package com.Project.ProjectC.service;

import com.Project.ProjectC.entity.*;
import com.Project.ProjectC.model.BookingInspectionMeasurementRequestDTO;
import com.Project.ProjectC.model.BookingInspectionMeasurementResponseDTO;
import com.Project.ProjectC.model.BookingInspectionRequestDTO;
import com.Project.ProjectC.model.BookingInspectionResponseDTO;
import com.Project.ProjectC.repository.*;

import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.OffsetDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class BookingInspectionService {
    private final BookingInspectionRepository inspections;
    private final BookingRepository bookings;
    private final InspectionChecklistRepository checklists;
    private final InspectionChecklistItemRepository checklistItems;
    private final TechnicianProfileRepository technicians;
    private final BookingAssignmentRepository assignments;
    private final BookingInspectionMeasurementRepository measurementRows;
    private final InspectionChecklistItemReasonRepository reasons;

    @Transactional
    public BookingInspectionResponseDTO create(BookingInspectionRequestDTO request) {
        Booking booking = booking(request.getBookingId());
        InspectionChecklist checklist = checklist(request.getChecklistId());
        InspectionChecklistItem checklistItem = request.getChecklistItemId() == null
                ? null : checklistItem(request.getChecklistItemId(), checklist);
        TechnicianProfile technician = technician(request.getTechnicianProfileId());
        if (!assignments.existsByBooking_IdAndTechnicianProfile_Id(
                booking.getId(), technician.getId())) {
            throw badRequest("Technician must be assigned to the booking before inspection.");
        }
        if (checklistItem != null && inspections.existsByBooking_IdAndChecklistItem_IdAndTechnicianProfile_Id(
                booking.getId(), checklistItem.getId(), technician.getId())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "A booking inspection already exists for this checklist item and technician.");
        }

        BookingInspection inspection = new BookingInspection();
        inspection.setBooking(booking);
        inspection.setChecklist(checklist);
        inspection.setChecklistItem(checklistItem);
        inspection.setTechnicianProfile(technician);
        apply(inspection, request);
        BookingInspection saved = inspections.saveAndFlush(inspection);
        replaceMeasurements(saved, request.getMeasurements());
        return response(saved);
    }

    @Transactional(readOnly = true)
    public Page<BookingInspectionResponseDTO> list(
            Long bookingId,
            Long checklistId,
            Long technicianProfileId,
            String status,
            int page,
            int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("id").ascending());
        return inspections.search(
                        bookingId, checklistId, technicianProfileId, status, pageable)
                .map(this::response);
    }

    @Transactional(readOnly = true)
    public BookingInspectionResponseDTO get(Long id) {
        return response(inspections.findDetailedById(id)
                .orElseThrow(() -> notFound("Booking inspection not found.")));
    }

    @Transactional
    public BookingInspectionResponseDTO updateResult(Long id, String result) {
        BookingInspection inspection = inspections.findForUpdate(id)
                .orElseThrow(() -> notFound("Booking inspection not found."));
        inspection.setResult(result);
        return response(inspections.saveAndFlush(inspection));
    }

    @Transactional
    public BookingInspectionResponseDTO update(
            Long id, BookingInspectionRequestDTO request) {
        BookingInspection inspection =
                inspections.findForUpdate(id)
                        .orElseThrow(() -> notFound("Booking inspection not found."));
        if (!inspection.getBooking().getId().equals(request.getBookingId())
                || !inspection.getChecklist().getId().equals(request.getChecklistId())
                || !inspection.getTechnicianProfile().getId()
                        .equals(request.getTechnicianProfileId())) {
            throw badRequest(
                    "Booking, checklist, and technician cannot be changed through this API.");
        }
        if (request.getChecklistItemId() != null
                && (inspection.getChecklistItem() == null
                        || !inspection.getChecklistItem().getId().equals(request.getChecklistItemId()))) {
            throw badRequest("Checklist item cannot be changed through this API.");
        }
        apply(inspection, request);
        BookingInspection saved = inspections.saveAndFlush(inspection);
        if (request.getMeasurements() != null) {
            replaceMeasurements(saved, request.getMeasurements());
        }
        return response(saved);
    }

    private BookingInspectionResponseDTO response(BookingInspection inspection) {
        List<BookingInspectionMeasurementResponseDTO> measurements =
                measurementRows.findForInspection(inspection.getId()).stream()
                        .map(BookingInspectionMeasurementResponseDTO::new)
                        .toList();
        return new BookingInspectionResponseDTO(inspection, measurements);
    }

    private void replaceMeasurements(
            BookingInspection inspection,
            List<BookingInspectionMeasurementRequestDTO> requestedMeasurements) {
        measurementRows.deleteForInspection(inspection.getId());
        if (requestedMeasurements == null || requestedMeasurements.isEmpty()) return;
        if (inspection.getChecklistItem() == null) {
            throw badRequest("Measurements require a checklist item.");
        }

        Set<Long> reasonIds = new HashSet<>();
        List<BookingInspectionMeasurement> savedMeasurements = requestedMeasurements.stream()
                .map(request -> {
                    if (!reasonIds.add(request.checklistItemReasonId())) {
                        throw badRequest("A measurable reason can appear only once per checklist item.");
                    }
                    InspectionChecklistItemReason reason = reasons.findById(request.checklistItemReasonId())
                            .orElseThrow(() -> notFound("Checklist item reason not found."));
                    if (!reason.isMeasurable()) {
                        throw badRequest("The selected checklist item reason is not measurable.");
                    }
                    if (!reason.getChecklistItem().getId()
                            .equals(inspection.getChecklistItem().getId())) {
                        throw badRequest("Measurement reason does not belong to this checklist item.");
                    }
                    BookingInspectionMeasurement measurement = new BookingInspectionMeasurement();
                    measurement.setBookingInspection(inspection);
                    measurement.setChecklistItemReason(reason);
                    measurement.setMeasurementValue(request.measurementValue());
                    measurement.setMeasurementUnit(request.measurementUnit().trim());
                    return measurement;
                })
                .toList();
        measurementRows.saveAllAndFlush(savedMeasurements);
    }

    private void apply(BookingInspection inspection, BookingInspectionRequestDTO request) {
        String status = request.getStatus() == null ? inspection.getStatus() : request.getStatus();
        inspection.setStatus(status);
        if (request.getChecklistItemId() != null) {
            inspection.setChecklistItem(checklistItem(
                    request.getChecklistItemId(), inspection.getChecklist()));
        }
        if (request.getImageBase64() != null) {
            inspection.setImageBase64(clean(request.getImageBase64()));
        }
        if (request.getResult() != null) inspection.setResult(request.getResult());
        if (request.getTechnicianNotes() != null) {
            inspection.setTechnicianNotes(clean(request.getTechnicianNotes()));
        }
        if ("in_progress".equals(status) || "completed".equals(status)) {
            if (request.getStartedAt() != null) inspection.setStartedAt(request.getStartedAt());
            if (inspection.getStartedAt() == null) inspection.setStartedAt(OffsetDateTime.now());
        } else if (request.getStartedAt() != null) {
            throw badRequest("Started time is valid only for in-progress or completed inspections.");
        }

        if ("completed".equals(status)) {
            if (request.getCompletedAt() != null) {
                inspection.setCompletedAt(request.getCompletedAt());
            }
            if (inspection.getCompletedAt() == null) {
                inspection.setCompletedAt(OffsetDateTime.now());
            }
        } else if (request.getCompletedAt() != null) {
            throw badRequest("Completed time is valid only for completed inspections.");
        } else {
            inspection.setCompletedAt(null);
        }

        if (inspection.getStartedAt() != null
                && inspection.getCompletedAt() != null
                && inspection.getCompletedAt().isBefore(inspection.getStartedAt())) {
            throw badRequest("Completed time cannot be earlier than started time.");
        }
    }

    private Booking booking(Long id) {
        Booking booking =
                bookings.findDetailedById(id)
                        .orElseThrow(() -> notFound("Booking not found."));
        if ("cancelled".equals(booking.getStatus()) || "rejected".equals(booking.getStatus())) {
            throw badRequest("Cancelled or rejected bookings cannot be inspected.");
        }
        return booking;
    }

    private InspectionChecklist checklist(Long id) {
        InspectionChecklist checklist =
                checklists.findDetailedById(id)
                        .orElseThrow(() -> notFound("Inspection checklist not found."));
        if (!"active".equals(checklist.getStatus())) {
            throw badRequest("Inspection checklist must be active.");
        }
        return checklist;
    }

    private InspectionChecklistItem checklistItem(Long id, InspectionChecklist checklist) {
        InspectionChecklistItem item = checklistItems.findDetailedById(id)
                .orElseThrow(() -> notFound("Inspection checklist item not found."));
        if (!item.getChecklist().getId().equals(checklist.getId())) {
            throw badRequest("Checklist item does not belong to the inspection checklist.");
        }
        return item;
    }

    private TechnicianProfile technician(Long id) {
        TechnicianProfile technician =
                technicians.findById(id).orElseThrow(() -> notFound("Technician not found."));
        if (technician.getUser().getDeletedAt() != null
                || !"active".equals(technician.getUser().getStatus())) {
            throw badRequest("Technician account must be active.");
        }
        return technician;
    }

    private String clean(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }

    private ResponseStatusException badRequest(String message) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, message);
    }

    private ResponseStatusException notFound(String message) {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, message);
    }
}
