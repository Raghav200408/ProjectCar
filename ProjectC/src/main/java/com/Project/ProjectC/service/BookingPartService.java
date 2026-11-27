package com.Project.ProjectC.service;

import com.Project.ProjectC.entity.Booking;
import com.Project.ProjectC.entity.BookingPart;
import com.Project.ProjectC.entity.InspectionChecklistItem;
import com.Project.ProjectC.model.BookingPartItemRequestDTO;
import com.Project.ProjectC.model.BookingPartResponseDTO;
import com.Project.ProjectC.model.BookingPartOptionDTO;
import com.Project.ProjectC.model.BookingPartsRequestDTO;
import com.Project.ProjectC.repository.BookingPartRepository;
import com.Project.ProjectC.repository.BookingRepository;
import com.Project.ProjectC.repository.InspectionChecklistItemRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@RequiredArgsConstructor
public class BookingPartService {
    private final BookingPartRepository bookingParts;
    private final BookingRepository bookings;
    private final InspectionChecklistItemRepository checklistItems;

    @Transactional(readOnly = true)
    public List<BookingPartOptionDTO> listOptions() {
        return checklistItems.findAllActiveForParts().stream()
                .map(BookingPartOptionDTO::new)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<BookingPartResponseDTO> listBookingParts(Long bookingId) {
        if (!bookings.existsById(bookingId)) {
            throw notFound("Booking not found.");
        }
        return bookingParts.findByBooking_IdOrderByCreatedAtAsc(bookingId).stream()
                .map(BookingPartResponseDTO::new)
                .toList();
    }

    @Transactional
    public List<BookingPartResponseDTO> addParts(BookingPartsRequestDTO request) {
        Booking booking = bookings.findDetailedById(request.bookingId())
                .orElseThrow(() -> notFound("Booking not found."));

        List<BookingPart> parts = request.parts().stream()
                .map(item -> toBookingPart(booking, item))
                .toList();
        return bookingParts.saveAllAndFlush(parts).stream()
                .map(BookingPartResponseDTO::new)
                .toList();
    }

    private BookingPart toBookingPart(Booking booking, BookingPartItemRequestDTO request) {
        InspectionChecklistItem checklistItem = checklistItems.findDetailedById(request.checklistItemId())
                .orElseThrow(() -> notFound("Inspection checklist item not found."));
        if (!"active".equals(checklistItem.getStatus())
                || !"active".equals(checklistItem.getChecklist().getStatus())) {
            throw badRequest("Selected checklist item must be active.");
        }

        BookingPart part = new BookingPart();
        part.setBooking(booking);
        part.setName(checklistItem.getCheckName());
        part.setQuantity(request.quantity());
        part.setUnitPrice(request.unitPrice());
        part.setStatus("requested");
        return part;
    }

    private ResponseStatusException badRequest(String message) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, message);
    }

    private ResponseStatusException notFound(String message) {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, message);
    }
}
