package com.Project.ProjectC.repository;

import com.Project.ProjectC.entity.InspectionChecklistItem;

import jakarta.persistence.LockModeType;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.List;

public interface InspectionChecklistItemRepository
        extends JpaRepository<InspectionChecklistItem, Long> {
    @EntityGraph(attributePaths = "checklist")
    Optional<InspectionChecklistItem> findDetailedById(Long id);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @EntityGraph(attributePaths = "checklist")
    @Query("select i from InspectionChecklistItem i where i.id = :id")
    Optional<InspectionChecklistItem> findForUpdate(@Param("id") Long id);

    @EntityGraph(attributePaths = "checklist")
    @Query(
            """
            select i from InspectionChecklistItem i
            where (:checklistId is null or i.checklist.id = :checklistId)
            and (:status is null or i.status = :status)
            """)
    Page<InspectionChecklistItem> search(
            @Param("checklistId") Long checklistId,
            @Param("status") String status,
            Pageable pageable);

    @EntityGraph(attributePaths = "checklist")
    @Query(
            """
            select i from InspectionChecklistItem i
            where i.checklist.id = :checklistId
            and (:status is null or i.status = :status)
            order by i.displayOrder asc, i.id asc
            """)
    List<InspectionChecklistItem> findAllByChecklistId(
            @Param("checklistId") Long checklistId,
            @Param("status") String status);

    @Query("""
            select i from InspectionChecklistItem i
            where i.checklist.id in :checklistIds and i.status = 'active'
            order by i.checklist.id asc, i.displayOrder asc, i.id asc
            """)
    List<InspectionChecklistItem> findActiveByChecklistIds(
            @Param("checklistIds") List<Long> checklistIds);

    @EntityGraph(attributePaths = "checklist")
    @Query("""
            select i from InspectionChecklistItem i
            where i.status = 'active' and i.checklist.status = 'active'
            order by i.checklist.name asc, i.displayOrder asc, i.id asc
            """)
    List<InspectionChecklistItem> findAllActiveForParts();
}
