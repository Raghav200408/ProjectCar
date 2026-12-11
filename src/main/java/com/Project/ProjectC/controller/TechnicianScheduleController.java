package com.Project.ProjectC.controller;

import com.Project.ProjectC.model.TechnicianScheduleResponseDTO;
import com.Project.ProjectC.service.TechnicianScheduleService;
import jakarta.validation.constraints.Positive;
import java.time.LocalDate;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/technicians")
@RequiredArgsConstructor
public class TechnicianScheduleController {
    private final TechnicianScheduleService service;

    /** Manager only (SecurityConfig). Without technicianProfileId: all active technicians + unassigned bookings. */
    @GetMapping("/schedule")
    public TechnicianScheduleResponseDTO getSchedule(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
            @RequestParam(required = false) @Positive Long technicianProfileId) {
        return service.getSchedule(from, to, technicianProfileId);
    }
}
