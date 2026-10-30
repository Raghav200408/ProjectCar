package com.Project.ProjectC.repository;

import com.Project.ProjectC.entity.BookingInspectionResult;

import jakarta.persistence.LockModeType;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface BookingInspectionResultRepository
        extends JpaRepository<BookingInspectionResult, Long> {
    @EntityGraph(attributePaths = {"bookingInspection", "bookingInspection.booking", "checklistItem"})
    Optional<BookingInspectionResult> findDetailedById(Long id);

    boolean existsByBookingInspection_IdAndChecklistItem_Id(
            Long bookingInspectionId, Long checklistItemId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @EntityGraph(attributePaths = {"bookingInspection", "bookingInspection.booking", "checklistItem"})
    @Query("select r from BookingInspectionResult r where r.id = :id")
    Optional<BookingInspectionResult> findForUpdate(@Param("id") Long id);

    @EntityGraph(attributePaths = {"bookingInspection", "bookingInspection.booking", "checklistItem"})
    @Query(
            """
            select r from BookingInspectionResult r
            where (:inspectionId is null or r.bookingInspection.id = :inspectionId)
            and (:itemId is null or r.checklistItem.id = :itemId)
            and (:result is null or r.result = :result)
            """)
    Page<BookingInspectionResult> search(
            @Param("inspectionId") Long inspectionId,
            @Param("itemId") Long itemId,
            @Param("result") String result,
            Pageable pageable);
}
