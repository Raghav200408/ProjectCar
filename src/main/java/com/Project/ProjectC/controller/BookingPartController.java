package com.Project.ProjectC.controller;

import com.Project.ProjectC.model.BookingPartResponseDTO;
import com.Project.ProjectC.model.BookingPartOptionDTO;
import com.Project.ProjectC.model.BookingPartsRequestDTO;
import com.Project.ProjectC.service.BookingPartService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/bookingParts")
@RequiredArgsConstructor
public class BookingPartController {
    private final BookingPartService service;

    @GetMapping("/options")
    public List<BookingPartOptionDTO> listOptions() {
        return service.listOptions();
    }

    @GetMapping
    public List<BookingPartResponseDTO> listBookingParts(@RequestParam @Positive Long bookingId) {
        return service.listBookingParts(bookingId);
    }

    @PostMapping
    public ResponseEntity<List<BookingPartResponseDTO>> addParts(
            @Valid @RequestBody BookingPartsRequestDTO request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.addParts(request));
    }
}
