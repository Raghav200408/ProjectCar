package com.Project.ProjectC.repository;

import com.Project.ProjectC.entity.TechnicianAttendance;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TechnicianAttendanceRepository extends JpaRepository<TechnicianAttendance, Long> {
    List<TechnicianAttendance> findByAttendanceDateBetween(LocalDate from, LocalDate to);

    List<TechnicianAttendance> findByAttendanceDate(LocalDate date);

    Optional<TechnicianAttendance> findByTechnicianProfile_IdAndAttendanceDate(Long technicianProfileId, LocalDate date);
}
