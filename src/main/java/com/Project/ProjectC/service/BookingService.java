package com.Project.ProjectC.service;

import com.Project.ProjectC.entity.*;
import com.Project.ProjectC.model.BookingDetailsResponseDTO;
import com.Project.ProjectC.model.BookingListItemDTO;
import com.Project.ProjectC.model.BookingRequestDTO;
import com.Project.ProjectC.model.BookingResponseDTO;
import com.Project.ProjectC.model.BookingSelectionDTO;
import com.Project.ProjectC.model.RescheduleBookingRequestDTO;
import com.Project.ProjectC.repository.*;
import com.Project.ProjectC.security.service.CustomUserDetails;
import java.math.BigDecimal;
import java.time.LocalTime;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.ThreadLocalRandom;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class BookingService {
    private final BookingRepository bookings;
    private final BookingAssignmentRepository assignments;
    private final UserRepository users;
    private final VehicleRepository vehicles;
    private final ServiceCatalogRepository catalogs;
    private final ServiceItemRepository services;
    private final BookingDateRules dateRules;
    private final BookingPartService bookingPartService;
    private final NotificationService notifications;

    @Transactional
    public BookingResponseDTO createBooking(BookingRequestDTO request) {
        checkDate(request.getPreferredDate(), false);
        dateRules.checkPreferredTime(request.getPreferredDate(), request.getPreferredTime());
        Booking booking = buildBooking(request);
        applyLocation(booking, request);
        addSelection(booking, request.getServiceCatalogId(), request.getServiceId());
        booking = bookings.saveAndFlush(booking);
        notifyBookingCreated(booking);
        return new BookingResponseDTO(booking);
    }

    private Booking buildBooking(BookingRequestDTO request) {
        User customer = customer(request.getCustomerId());
        Vehicle vehicle = vehicle(request.getVehicleId());
        if (!vehicle.getCustomer().getId().equals(customer.getId())) {
            throw badRequest("Selected vehicle does not belong to the booking customer.");
        }
        if (!"active".equals(vehicle.getStatus())) {
            throw badRequest("Vehicle must be active to create a booking.");
        }

        Booking booking = new Booking();
        booking.setBookingReference(nextReference());
        booking.setCustomer(customer);
        booking.setVehicle(vehicle);
        applySelection(booking, request);
        applyUpdates(booking, request);
        return booking;
    }

    /**
     * @param customerRules true for a customer (or a request without a signed-in manager): the date
     *     must be within today .. today + 30 days. Sundays and holidays are refused for everyone.
     */
    @Transactional
    public List<BookingResponseDTO> createBookings(
            BookingRequestDTO request, boolean customerRules) {
        checkDate(request.getPreferredDate(), customerRules);
        dateRules.checkPreferredTime(request.getPreferredDate(), request.getPreferredTime());
        if (customerRules) requireLocation(request);
        List<BookingSelectionDTO> selections = request.getItems();
        if (selections == null || selections.isEmpty()) {
            BookingSelectionDTO selection = new BookingSelectionDTO();
            selection.setServiceCatalogId(request.getServiceCatalogId());
            selection.setServiceId(request.getServiceId());
            selections = List.of(selection);
        }
        validateUniqueSelections(selections);
        BookingSelectionDTO first = selections.get(0);
        BookingRequestDTO primary = copyRequestWithSelection(request, first);
        Booking booking = buildBooking(primary);
        applyLocation(booking, request);

        BigDecimal total = BigDecimal.ZERO;
        for (BookingSelectionDTO selection : selections) {
            total =
                    total.add(
                            addSelection(
                                    booking,
                                    selection.getServiceCatalogId(),
                                    selection.getServiceId()));
        }
        booking.setBookingPrice(total);
        booking = bookings.saveAndFlush(booking);
        notifyBookingCreated(booking);
        return List.of(new BookingResponseDTO(booking));
    }

    private void notifyBookingCreated(Booking booking) {
        boolean awaitingConfirmation = "requested".equals(booking.getStatus());
        notifications.notifyUser(
                booking.getCustomer(),
                booking,
                awaitingConfirmation ? "booking_request_received" : "booking_confirmed",
                awaitingConfirmation ? "Booking request received" : "Booking confirmed",
                awaitingConfirmation
                        ? "Your booking "
                                + booking.getBookingReference()
                                + " has been received. We will confirm it after review."
                        : "Your booking " + booking.getBookingReference() + " is confirmed.");
        if (awaitingConfirmation) {
            notifications.notifyManagers(
                    booking,
                    "booking_requested",
                    "New booking to review",
                    "Review and confirm booking " + booking.getBookingReference() + ".");
        }
    }

    private BookingRequestDTO copyRequestWithSelection(
            BookingRequestDTO request, BookingSelectionDTO selection) {
        BookingRequestDTO copy = new BookingRequestDTO();
        copy.setCustomerId(request.getCustomerId());
        copy.setVehicleId(request.getVehicleId());
        copy.setServiceCatalogId(selection.getServiceCatalogId());
        copy.setServiceId(selection.getServiceId());
        copy.setPreferredDate(request.getPreferredDate());
        copy.setPreferredTime(request.getPreferredTime());
        copy.setPreferredContactMethod(request.getPreferredContactMethod());
        copy.setCustomerNotes(request.getCustomerNotes());
        copy.setManagerNotes(request.getManagerNotes());
        copy.setCurrency(request.getCurrency());
        copy.setStatus(request.getStatus());
        return copy;
    }

    private BigDecimal addSelection(Booking booking, Long catalogId, Long serviceId) {
        BookingServiceSelection selection = new BookingServiceSelection();
        if (catalogId != null) {
            ServiceCatalog catalog = catalog(catalogId);
            if (!"active".equals(catalog.getStatus())) {
                throw badRequest("Service catalog must be active to create a booking.");
            }
            selection.setServiceCatalog(catalog);
            selection.setPrice(
                    catalog.getPackagePrice() == null
                            ? BigDecimal.ZERO
                            : catalog.getPackagePrice());
        } else if (serviceId != null) {
            ServiceItem item = service(serviceId);
            if (!"active".equals(item.getStatus())
                    || !"active".equals(item.getServiceCatalog().getStatus())) {
                throw badRequest("Service and its catalog must be active to create a booking.");
            }
            if (!item.isIndividuallyBookable()) {
                throw badRequest("Selected service is not individually bookable.");
            }
            selection.setServiceItem(item);
            selection.setPrice(
                    item.getIndividualPrice() == null
                            ? BigDecimal.ZERO
                            : item.getIndividualPrice());
        } else {
            throw badRequest("Each booking item must select a service or service package.");
        }
        booking.addServiceSelection(selection);
        return selection.getPrice();
    }

    private void validateUniqueSelections(List<BookingSelectionDTO> selections) {
        long uniqueCount =
                selections.stream()
                        .map(
                                item ->
                                        item.getServiceCatalogId() != null
                                                ? "catalog:" + item.getServiceCatalogId()
                                                : "service:" + item.getServiceId())
                        .distinct()
                        .count();
        if (uniqueCount != selections.size()) {
            throw badRequest("The same service cannot be added to a booking more than once.");
        }
    }

    @Transactional
    public Page<BookingListItemDTO> listBookings(
            Long customerId,
            Long vehicleId,
            Long catalogId,
            Long serviceId,
            String status,
            String dateView,
            String query,
            int page,
            int size) {
        String term = query == null || query.isBlank() ? null : query.trim();
        Page<Booking> found =
                bookings.search(
                        customerId,
                        vehicleId,
                        catalogId,
                        serviceId,
                        status,
                        dateView,
                        term,
                        PageRequest.of(page, size));
        if (found.isEmpty())
            return found.map(booking -> new BookingListItemDTO(booking, List.of()));

        List<Long> ids = found.map(Booking::getId).getContent();
        // Fills the bookings already in this transaction, so the mapping below runs no query per
        // row.
        bookings.findDetailedByIdIn(ids);
        Map<Long, List<BookingAssignment>> assignmentsByBooking =
                assignments
                        .findByBooking_IdInAndStatusNotInOrderByIdAsc(
                                ids, List.of("cancelled", "rejected"))
                        .stream()
                        .collect(Collectors.groupingBy(item -> item.getBooking().getId()));
        return found.map(
                booking -> {
                    bookingPartService.reconcileArrivalStatus(booking);
                    return new BookingListItemDTO(
                            booking, assignmentsByBooking.getOrDefault(booking.getId(), List.of()));
                });
    }

    @Transactional(readOnly = true)
    public BookingResponseDTO getBooking(Long id) {
        return new BookingResponseDTO(
                bookings.findDetailedById(id).orElseThrow(() -> notFound("Booking not found.")));
    }

    @Transactional(readOnly = true)
    public BookingDetailsResponseDTO getBookingDetails(Long id, Long assignmentId) {
        Booking booking =
                bookings.findDetailedById(id).orElseThrow(() -> notFound("Booking not found."));

        BookingAssignment assignment =
                assignmentId == null
                        ? assignments.findFirstByBooking_IdOrderByAssignedAtDesc(id).orElse(null)
                        : assignments
                                .findDetailedById(assignmentId)
                                .orElseThrow(() -> notFound("Booking assignment not found."));
        if (assignment != null && !booking.getId().equals(assignment.getBooking().getId())) {
            throw badRequest("Booking assignment does not belong to this booking.");
        }

        return new BookingDetailsResponseDTO(
                booking, assignment == null ? null : assignment.getNotes());
    }

    @Transactional
    public BookingResponseDTO updateBooking(
            Long id, BookingRequestDTO request, boolean customerRules) {
        Booking booking =
                bookings.findForUpdate(id).orElseThrow(() -> notFound("Booking not found."));
        validateImmutableFields(booking, request);
        if (request.getItems() != null && !request.getItems().isEmpty()) {
            if (!"completed".equals(booking.getStatus())
                    || !"confirmed".equals(request.getStatus()))
                throw badRequest("Services can only be added when reopening a completed booking.");
            boolean added = false;
            for (BookingSelectionDTO item : request.getItems()) {
                boolean exists =
                        booking.getServiceSelections().stream()
                                .anyMatch(
                                        existing ->
                                                Objects.equals(
                                                                existing.getServiceCatalog() == null
                                                                        ? null
                                                                        : existing.getServiceCatalog()
                                                                                .getId(),
                                                                item.getServiceCatalogId())
                                                        && Objects.equals(
                                                                existing.getServiceItem() == null
                                                                        ? null
                                                                        : existing.getServiceItem()
                                                                                .getId(),
                                                                item.getServiceId()));
                if (!exists) {
                    BigDecimal price =
                            addSelection(booking, item.getServiceCatalogId(), item.getServiceId());
                    booking.setBookingPrice(
                            (booking.getBookingPrice() == null
                                            ? BigDecimal.ZERO
                                            : booking.getBookingPrice())
                                    .add(price));
                    added = true;
                }
            }
            if (!added) throw badRequest("Select a new service to reopen this booking.");
        }
        // Check changed appointments, while allowing other edits to historical bookings.
        if (!Objects.equals(booking.getPreferredDate(), request.getPreferredDate())
                || !Objects.equals(booking.getPreferredTime(), request.getPreferredTime())) {
            checkDate(request.getPreferredDate(), customerRules);
            dateRules.checkPreferredTime(request.getPreferredDate(), request.getPreferredTime());
        }
        applyUpdates(booking, request);
        // The status and reopen screens send no location: keep the saved one.
        if (request.getServiceAddress() != null) applyLocation(booking, request);
        return new BookingResponseDTO(bookings.saveAndFlush(booking));
    }

    private void requireLocation(BookingRequestDTO request) {
        if (clean(request.getServiceAddress()) == null) {
            throw badRequest("Select the service location.");
        }
        if (clean(request.getAddressDetails()) == null) {
            throw badRequest("Enter the flat or house number for the service location.");
        }
    }

    private void applyLocation(Booking booking, BookingRequestDTO request) {
        booking.setServiceAddress(clean(request.getServiceAddress()));
        booking.setAddressDetails(clean(request.getAddressDetails()));
        booking.setLandmark(clean(request.getLandmark()));
        booking.setLatitude(request.getLatitude());
        booking.setLongitude(request.getLongitude());
        booking.setPlaceId(clean(request.getPlaceId()));
    }

    private void validateImmutableFields(Booking booking, BookingRequestDTO request) {
        if (!booking.getCustomer().getId().equals(request.getCustomerId())) {
            throw badRequest("Booking customer cannot be changed through this API.");
        }
        if (!booking.getVehicle().getId().equals(request.getVehicleId())) {
            throw badRequest("Booking vehicle cannot be changed through this API.");
        }
        Long catalogId =
                booking.getServiceCatalog() == null ? null : booking.getServiceCatalog().getId();
        Long serviceId = booking.getServiceItem() == null ? null : booking.getServiceItem().getId();
        if (!Objects.equals(catalogId, request.getServiceCatalogId())
                || !Objects.equals(serviceId, request.getServiceId())) {
            throw badRequest("Booked package or service cannot be changed through this API.");
        }
    }

    @Transactional
    public BookingResponseDTO rescheduleBooking(
            Long id, RescheduleBookingRequestDTO request, CustomUserDetails principal) {
        Booking booking =
                bookings.findForUpdate(id).orElseThrow(() -> notFound("Booking not found."));
        boolean manager =
                principal != null
                        && principal.getAuthorities().stream()
                                .anyMatch(
                                        authority ->
                                                "ROLE_MANAGER".equals(authority.getAuthority()));
        if (!manager
                && (principal == null
                        || booking.getCustomer() == null
                        || !booking.getCustomer().getId().equals(principal.getUserId()))) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN, "You can only reschedule your own bookings.");
        }
        if (!java.util.Set.of("requested", "confirmed", "assigned").contains(booking.getStatus())) {
            throw badRequest("Only pending, confirmed, or assigned bookings can be rescheduled.");
        }
        if (request.getScheduledAt() == null
                || !request.getScheduledAt().isAfter(OffsetDateTime.now())) {
            throw badRequest("New appointment must be in the future.");
        }
        // Workshop-local date: the client sends UTC, so a late-evening time can be on the next UTC
        // day.
        OffsetDateTime workshopTime =
                request.getScheduledAt().atZoneSameInstant(dateRules.zone()).toOffsetDateTime();
        dateRules.checkOpen(workshopTime.toLocalDate());
        if (!manager) dateRules.checkCustomerWindow(workshopTime.toLocalDate());
        if (booking.getPreferredDate().equals(workshopTime.toLocalDate())
                && booking.getPreferredTime().equals(formatPreferredTime(workshopTime))) {
            throw badRequest("Select a different appointment time.");
        }
        booking.setPreviousScheduledAt(toScheduledAt(booking));
        booking.setPreferredDate(workshopTime.toLocalDate());
        booking.setPreferredTime(formatPreferredTime(workshopTime));
        booking.setRescheduledAt(OffsetDateTime.now());
        booking.setRescheduleReason(request.getReason().trim());
        return new BookingResponseDTO(bookings.saveAndFlush(booking));
    }

    private void checkDate(java.time.LocalDate date, boolean customerRules) {
        if (date == null) throw badRequest("Select a preferred date.");
        dateRules.checkNotPast(date);
        dateRules.checkOpen(date);
        if (customerRules) dateRules.checkCustomerWindow(date);
    }

    private void applySelection(Booking booking, BookingRequestDTO request) {
        if (request.getServiceCatalogId() != null) {
            ServiceCatalog catalog = catalog(request.getServiceCatalogId());
            if (!"active".equals(catalog.getStatus())) {
                throw badRequest("Service catalog must be active to create a booking.");
            }
            booking.setServiceCatalog(catalog);
            booking.setBookingPrice(
                    request.getBookingPrice() == null
                            ? catalog.getPackagePrice()
                            : request.getBookingPrice());
            booking.setCurrency(
                    request.getCurrency() == null ? catalog.getCurrency() : request.getCurrency());
            return;
        }

        ServiceItem item = service(request.getServiceId());
        if (!"active".equals(item.getStatus())
                || !"active".equals(item.getServiceCatalog().getStatus())) {
            throw badRequest("Service and its catalog must be active to create a booking.");
        }
        if (!item.isIndividuallyBookable()) {
            throw badRequest("Selected service is not individually bookable.");
        }
        booking.setServiceItem(item);
        booking.setBookingPrice(
                request.getBookingPrice() == null
                        ? item.getIndividualPrice()
                        : request.getBookingPrice());
        booking.setCurrency(
                request.getCurrency() == null
                        ? item.getServiceCatalog().getCurrency()
                        : request.getCurrency());
    }

    private void applyUpdates(Booking booking, BookingRequestDTO request) {
        booking.setPreferredDate(request.getPreferredDate());
        booking.setPreferredTime(request.getPreferredTime());
        booking.setPreferredContactMethod(request.getPreferredContactMethod());
        booking.setCustomerNotes(clean(request.getCustomerNotes()));
        booking.setManagerNotes(clean(request.getManagerNotes()));
        if (request.getBookingPrice() != null) booking.setBookingPrice(request.getBookingPrice());
        if (request.getCurrency() != null) booking.setCurrency(request.getCurrency());
        if (request.getStatus() != null) {
            booking.setStatus(request.getStatus());
            applyStatusTimestamps(booking, request.getStatus());
        }
    }

    @Transactional
    public ResponseEntity<String> updateStatus(
            Long id, String status, CustomUserDetails principal) {
        return updateStatus(id, status, null, principal);
    }

    @Transactional
    public ResponseEntity<String> updateStatus(
            Long id, String status, String reason, CustomUserDetails principal) {
        Optional<Booking> optionalBooking = bookings.findForUpdate(id);
        if (optionalBooking.isEmpty()) {
            return ResponseEntity.badRequest().body("Incorrect booking id provided");
        }
        Booking booking = optionalBooking.get();
        if ("cancelled".equals(status)) {
            boolean manager =
                    principal != null
                            && principal.getAuthorities().stream()
                                    .anyMatch(
                                            authority ->
                                                    "ROLE_MANAGER"
                                                            .equals(authority.getAuthority()));
            if (!manager
                    && (principal == null
                            || !booking.getCustomer().getId().equals(principal.getUserId())))
                throw new ResponseStatusException(
                        HttpStatus.FORBIDDEN, "You can only cancel your own bookings.");
            if (!manager
                    && java.util.Set.of(
                                    "assigned",
                                    "in_progress",
                                    "paused",
                                    "waiting_for_parts",
                                    "all_parts_arrived")
                            .contains(booking.getStatus())) {
                throw badRequest(
                        "A technician is assigned. Contact the manager to request cancellation.");
            }
            if (java.util.Set.of("completed", "ready_for_pickup", "cancelled", "rejected")
                    .contains(booking.getStatus()))
                throw badRequest("This booking can no longer be cancelled.");
        }
        if ("ready_for_pickup".equals(status)) {
            boolean manager =
                    principal != null
                            && principal.getAuthorities().stream()
                                    .anyMatch(
                                            authority ->
                                                    "ROLE_MANAGER"
                                                            .equals(authority.getAuthority()));
            if (!manager)
                throw new ResponseStatusException(
                        HttpStatus.FORBIDDEN,
                        "Only a manager can mark a booking ready for pickup.");
            if (!"completed".equals(booking.getStatus()))
                throw badRequest("Only completed bookings can be marked ready for pickup.");
        }
        String previousStatus = booking.getStatus();
        if ("cancelled".equals(status)) {
            if (reason == null || reason.isBlank())
                throw badRequest("Enter a cancellation reason.");
            booking.setCancellationReason(reason.trim());
            boolean manager =
                    principal != null
                            && principal.getAuthorities().stream()
                                    .anyMatch(
                                            authority ->
                                                    "ROLE_MANAGER"
                                                            .equals(authority.getAuthority()));
            booking.setCancelledBy(manager ? "Manager" : "Customer");
        }
        booking.setStatus(status);
        applyStatusTimestamps(booking, status);
        bookings.save(booking);
        if (!status.equals(previousStatus)) {
            if ("ready_for_pickup".equals(status))
                notifications.notifyUser(
                        booking.getCustomer(),
                        booking,
                        "ready_for_pickup",
                        "Ready for pickup",
                        "Your vehicle for booking "
                                + booking.getBookingReference()
                                + " is ready for pickup.");
            else if ("confirmed".equals(status)
                    || "cancelled".equals(status)
                    || "rescheduled".equals(status))
                notifications.notifyUser(
                        booking.getCustomer(),
                        booking,
                        "booking_" + status,
                        "Booking " + status,
                        "Booking " + booking.getBookingReference() + " is now " + status + ".");
        }
        return ResponseEntity.ok("Booking status updated");
    }

    private void applyStatusTimestamps(Booking booking, String status) {
        if ("cancelled".equals(status)) {
            if (booking.getCancelledAt() == null) booking.setCancelledAt(OffsetDateTime.now());
            booking.setCompletedAt(null);
        } else if ("completed".equals(status) || "ready_for_pickup".equals(status)) {
            if (booking.getCompletedAt() == null) booking.setCompletedAt(OffsetDateTime.now());
            booking.setCancelledAt(null);
        } else {
            booking.setCancelledAt(null);
            booking.setCompletedAt(null);
        }
    }

    private User customer(Long id) {
        User customer =
                users.findByIdAndDeletedAtIsNull(id)
                        .orElseThrow(() -> notFound("Customer not found."));
        if (!"customer".equals(customer.getRole().getName())) {
            throw badRequest("Booking customer must have the customer role.");
        }
        if (!"active".equals(customer.getStatus())) {
            throw badRequest("Customer account must be active to create a booking.");
        }
        if (customer.getPhone() == null || !customer.getPhone().matches("[0-9]{10}")) {
            throw badRequest("Add a valid 10-digit customer phone number before booking.");
        }
        return customer;
    }

    private Vehicle vehicle(Long id) {
        return vehicles.findByIdAndDeletedAtIsNull(id)
                .orElseThrow(() -> notFound("Vehicle not found."));
    }

    private ServiceCatalog catalog(Long id) {
        return catalogs.findByIdAndDeletedAtIsNull(id)
                .orElseThrow(() -> notFound("Service catalog not found."));
    }

    private ServiceItem service(Long id) {
        ServiceItem item =
                services.findByIdAndDeletedAtIsNull(id)
                        .orElseThrow(() -> notFound("Service not found."));
        if (item.getServiceCatalog().getDeletedAt() != null) throw notFound("Service not found.");
        return item;
    }

    private String nextReference() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");
        for (int attempt = 0; attempt < 10; attempt++) {
            String suffix = String.format("%06d", ThreadLocalRandom.current().nextInt(1_000_000));
            String reference = "BK-" + OffsetDateTime.now().format(formatter) + "-" + suffix;
            if (!bookings.existsByBookingReference(reference)) return reference;
        }
        throw new ResponseStatusException(
                HttpStatus.CONFLICT, "Unable to generate a unique booking reference.");
    }

    private String formatPreferredTime(OffsetDateTime dateTime) {
        return dateTime.format(DateTimeFormatter.ofPattern("hh:mm a", Locale.ENGLISH));
    }

    private OffsetDateTime toScheduledAt(Booking booking) {
        try {
            LocalTime time =
                    LocalTime.parse(
                            booking.getPreferredTime(),
                            DateTimeFormatter.ofPattern("hh:mm a", Locale.ENGLISH));
            return booking.getPreferredDate()
                    .atTime(time)
                    .atZone(ZoneId.of("Asia/Kolkata"))
                    .toOffsetDateTime();
        } catch (DateTimeParseException ex) {
            return null;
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
