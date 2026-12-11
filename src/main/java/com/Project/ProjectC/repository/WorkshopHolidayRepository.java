package com.Project.ProjectC.repository;

import com.Project.ProjectC.entity.WorkshopHoliday;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface WorkshopHolidayRepository extends JpaRepository<WorkshopHoliday, Long> {
    Optional<WorkshopHoliday> findByHolidayDate(LocalDate date);

    boolean existsByHolidayDate(LocalDate date);

    List<WorkshopHoliday> findByHolidayDateBetweenOrderByHolidayDateAsc(LocalDate from, LocalDate to);
}
