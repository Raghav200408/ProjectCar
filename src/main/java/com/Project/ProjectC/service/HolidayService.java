package com.Project.ProjectC.service;

import com.Project.ProjectC.entity.Booking;
import com.Project.ProjectC.entity.WorkshopHoliday;
import com.Project.ProjectC.model.AffectedBookingDTO;
import com.Project.ProjectC.model.HolidayCreatedResponseDTO;
import com.Project.ProjectC.model.HolidayRequestDTO;
import com.Project.ProjectC.model.HolidayResponseDTO;
import com.Project.ProjectC.repository.BookingRepository;
import com.Project.ProjectC.repository.WorkshopHolidayRepository;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class HolidayService {
    /** Bookings that still need the workshop on their date. */
    static final List<String> CLOSED_BOOKINGS = List.of("completed", "cancelled", "rejected");
    static final int MAX_RANGE_DAYS = 400;

    private final WorkshopHolidayRepository holidays;
    private final BookingRepository bookings;
    private final BookingDateRules dateRules;

    @Transactional(readOnly = true)
    public List<HolidayResponseDTO> list(LocalDate from, LocalDate to) {
        LocalDate start = from == null ? dateRules.today() : from;
        LocalDate end = to == null ? start.plusDays(365) : to;
        if (start.isAfter(end)) throw badRequest("The start date must be on or before the end date.");
        if (ChronoUnit.DAYS.between(start, end) > MAX_RANGE_DAYS) {
            throw badRequest("The date range can be " + MAX_RANGE_DAYS + " days or less.");
        }
        List<WorkshopHoliday> found = holidays.findByHolidayDateBetweenOrderByHolidayDateAsc(start, end);
        if (found.isEmpty()) return List.of();
        Map<LocalDate, Long> counts = bookings.countOpenByDates(
                        found.stream().map(WorkshopHoliday::getHolidayDate).toList(), CLOSED_BOOKINGS)
                .stream()
                .collect(Collectors.toMap(row -> (LocalDate) row[0], row -> (Long) row[1]));
        return found.stream()
                .map(holiday -> toDto(holiday, counts.getOrDefault(holiday.getHolidayDate(), 0L)))
                .toList();
    }

    @Transactional
    public HolidayCreatedResponseDTO create(HolidayRequestDTO request) {
        LocalDate date = request.date();
        if (date.isBefore(dateRules.today())) throw badRequest("Select today or a later date.");
        if (holidays.existsByHolidayDate(date)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "This date is already a holiday.");
        }
        WorkshopHoliday holiday = new WorkshopHoliday();
        holiday.setHolidayDate(date);
        holiday.setName(request.name().trim());
        holiday = holidays.saveAndFlush(holiday);
        List<AffectedBookingDTO> affected = affected(date);
        return new HolidayCreatedResponseDTO(toDto(holiday, affected.size()), affected);
    }

    @Transactional(readOnly = true)
    public List<AffectedBookingDTO> affectedBookings(Long id) {
        WorkshopHoliday holiday = holidays.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Holiday not found."));
        return affected(holiday.getHolidayDate());
    }

    @Transactional
    public void delete(Long id) {
        if (!holidays.existsById(id)) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Holiday not found.");
        holidays.deleteById(id);
    }

    private List<AffectedBookingDTO> affected(LocalDate date) {
        return bookings.findOpenOnDate(date, CLOSED_BOOKINGS).stream().map(HolidayService::toAffected).toList();
    }

    private static AffectedBookingDTO toAffected(Booking booking) {
        String customer = booking.getCustomer() == null ? null : join(
                booking.getCustomer().getFirstName(), booking.getCustomer().getLastName());
        String vehicle = booking.getVehicle() == null ? null : join(
                booking.getVehicle().getMake(), booking.getVehicle().getModel(), booking.getVehicle().getRegistrationNumber());
        return new AffectedBookingDTO(booking.getId(), booking.getBookingReference(), booking.getPreferredTime(),
                customer, vehicle, booking.getStatus());
    }

    private static String join(String... parts) {
        return Stream.of(parts).filter(part -> part != null && !part.isBlank()).collect(Collectors.joining(" "));
    }

    private static HolidayResponseDTO toDto(WorkshopHoliday holiday, long affected) {
        return new HolidayResponseDTO(holiday.getId(), holiday.getHolidayDate(), holiday.getName(), affected);
    }

    private static ResponseStatusException badRequest(String message) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, message);
    }
}
