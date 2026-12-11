package com.Project.ProjectC.repository;

import com.Project.ProjectC.entity.BookingInspectionMedia;
import java.util.List;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BookingInspectionMediaRepository extends JpaRepository<BookingInspectionMedia, Long> {
    @EntityGraph(attributePaths = {"checklistItem", "technicianProfile", "technicianProfile.user"})
    List<BookingInspectionMedia> findByBooking_IdAndDeletedAtIsNullOrderByCreatedAtAsc(Long bookingId);

    long countByBooking_IdAndChecklistItem_IdAndDeletedAtIsNull(Long bookingId, Long checklistItemId);

    boolean existsByPublicId(String publicId);

    List<BookingInspectionMedia> findTop100ByDeletedAtIsNotNullAndDestroyedAtIsNull();
}
