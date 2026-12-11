package com.Project.ProjectC.controller;

import com.Project.ProjectC.model.AffectedBookingDTO;
import com.Project.ProjectC.model.HolidayCreatedResponseDTO;
import com.Project.ProjectC.model.HolidayRequestDTO;
import com.Project.ProjectC.model.HolidayResponseDTO;
import com.Project.ProjectC.service.HolidayService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import java.time.LocalDate;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/** GET is open to all signed-in users (the booking pages need it). Changes are manager only (SecurityConfig). */
@RestController
@RequestMapping("/api/holidays")
@RequiredArgsConstructor
public class HolidayController {
    private final HolidayService service;

    @GetMapping
    public List<HolidayResponseDTO> list(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        return service.list(from, to);
    }

    @PostMapping
    public ResponseEntity<HolidayCreatedResponseDTO> create(@Valid @RequestBody HolidayRequestDTO request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(request));
    }

    @GetMapping("/{id}/bookings")
    public List<AffectedBookingDTO> affectedBookings(@PathVariable @Positive Long id) {
        return service.affectedBookings(id);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable @Positive Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
