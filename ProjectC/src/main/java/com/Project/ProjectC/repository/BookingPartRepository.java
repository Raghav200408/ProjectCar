package com.Project.ProjectC.repository;

import com.Project.ProjectC.entity.BookingPart;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface BookingPartRepository extends JpaRepository<BookingPart, Long> {
    List<BookingPart> findByBooking_IdOrderByCreatedAtAsc(Long bookingId);
}
