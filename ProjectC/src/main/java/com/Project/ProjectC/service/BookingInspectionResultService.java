package com.Project.ProjectC.service;

import com.Project.ProjectC.entity.BookingInspection;
import com.Project.ProjectC.entity.BookingInspectionResult;
import com.Project.ProjectC.entity.InspectionChecklistItem;
import com.Project.ProjectC.model.BookingInspectionResultRequestDTO;
import com.Project.ProjectC.model.BookingInspectionResultResponseDTO;
import com.Project.ProjectC.repository.BookingInspectionRepository;
import com.Project.ProjectC.repository.BookingInspectionResultRepository;
import com.Project.ProjectC.repository.InspectionChecklistItemRepository;

import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.OffsetDateTime;

@Service
@RequiredArgsConstructor
public class BookingInspectionResultService {
    private final BookingInspectionResultRepository results;
    private final BookingInspectionRepository inspections;
    private final InspectionChecklistItemRepository items;

    @Transactional
    public BookingInspectionResultResponseDTO create(
            BookingInspectionResultRequestDTO request) {
        BookingInspection inspection = inspection(request.getBookingInspectionId());
        InspectionChecklistItem item = item(request.getChecklistItemId());
        validateItemBelongsToInspection(item, inspection);
        if (results.existsByBookingInspection_IdAndChecklistItem_Id(
                inspection.getId(), item.getId())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "A result already exists for this checklist item and inspection.");
        }

        BookingInspectionResult result = new BookingInspectionResult();
        result.setBookingInspection(inspection);
        result.setChecklistItem(item);
        apply(result, request);
        return new BookingInspectionResultResponseDTO(results.saveAndFlush(result));
    }

    @Transactional(readOnly = true)
    public Page<BookingInspectionResultResponseDTO> list(
            Long bookingInspectionId,
            Long checklistItemId,
            String result,
            int page,
            int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("id").ascending());
        return results.search(bookingInspectionId, checklistItemId, result, pageable)
                .map(BookingInspectionResultResponseDTO::new);
    }

    @Transactional(readOnly = true)
    public BookingInspectionResultResponseDTO get(Long id) {
        return new BookingInspectionResultResponseDTO(
                results.findDetailedById(id)
                        .orElseThrow(() -> notFound("Booking inspection result not found.")));
    }

    @Transactional
    public BookingInspectionResultResponseDTO update(
            Long id, BookingInspectionResultRequestDTO request) {
        BookingInspectionResult result =
                results.findForUpdate(id)
                        .orElseThrow(() -> notFound("Booking inspection result not found."));
        if (!result.getBookingInspection().getId().equals(request.getBookingInspectionId())
                || !result.getChecklistItem().getId().equals(request.getChecklistItemId())) {
            throw badRequest(
                    "Inspection and checklist item cannot be changed through this API.");
        }
        apply(result, request);
        return new BookingInspectionResultResponseDTO(results.saveAndFlush(result));
    }

    private void apply(
            BookingInspectionResult result, BookingInspectionResultRequestDTO request) {
        if (request.getMeasurementValue() != null
                && (request.getMeasurementUnit() == null
                        || request.getMeasurementUnit().isBlank())) {
            throw badRequest("Measurement unit is required when a measurement value is supplied.");
        }

        result.setResult(request.getResult());
        result.setTechnicianNotes(clean(request.getTechnicianNotes()));
        result.setMeasurementValue(request.getMeasurementValue());
        result.setMeasurementUnit(clean(request.getMeasurementUnit()));
        if ("not_checked".equals(request.getResult())) {
            result.setCheckedAt(null);
        } else {
            result.setCheckedAt(
                    request.getCheckedAt() == null ? OffsetDateTime.now() : request.getCheckedAt());
        }
    }

    private BookingInspection inspection(Long id) {
        return inspections.findDetailedById(id)
                .orElseThrow(() -> notFound("Booking inspection not found."));
    }

    private InspectionChecklistItem item(Long id) {
        InspectionChecklistItem item =
                items.findDetailedById(id)
                        .orElseThrow(() -> notFound("Inspection checklist item not found."));
        if (!"active".equals(item.getStatus())) {
            throw badRequest("Inspection checklist item must be active.");
        }
        return item;
    }

    private void validateItemBelongsToInspection(
            InspectionChecklistItem item, BookingInspection inspection) {
        if (!item.getChecklist().getId().equals(inspection.getChecklist().getId())) {
            throw badRequest("Checklist item does not belong to the inspection checklist.");
        }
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
