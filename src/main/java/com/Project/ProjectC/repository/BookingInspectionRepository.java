package com.Project.ProjectC.repository;

import com.Project.ProjectC.entity.BookingInspection;

import jakarta.persistence.LockModeType;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface BookingInspectionRepository extends JpaRepository<BookingInspection, Long> {
    @EntityGraph(attributePaths = {"checklist", "checklist.inspections", "checklistItem", "technicianProfile", "technicianProfile.user"})
    java.util.List<BookingInspection> findByBooking_IdOrderByUpdatedAtDesc(Long bookingId);
    boolean existsByBooking_IdAndChecklistItem_IdAndTechnicianProfile_Id(
            Long bookingId, Long checklistItemId, Long technicianProfileId);

    @EntityGraph(attributePaths = {"booking", "checklist", "technicianProfile", "technicianProfile.user"})
    Optional<BookingInspection> findDetailedById(Long id);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @EntityGraph(attributePaths = {"booking", "checklist", "technicianProfile", "technicianProfile.user"})
    @Query("select i from BookingInspection i where i.id = :id")
    Optional<BookingInspection> findForUpdate(@Param("id") Long id);

    @EntityGraph(attributePaths = {"booking", "checklist", "technicianProfile", "technicianProfile.user"})
    @Query(
            """
            select i from BookingInspection i
            where (:bookingId is null or i.booking.id = :bookingId)
            and (:checklistId is null or i.checklist.id = :checklistId)
            and (:technicianId is null or i.technicianProfile.id = :technicianId)
            and (:status is null or i.status = :status)
            """)
    Page<BookingInspection> search(
            @Param("bookingId") Long bookingId,
            @Param("checklistId") Long checklistId,
            @Param("technicianId") Long technicianId,
            @Param("status") String status,
            Pageable pageable);
}
