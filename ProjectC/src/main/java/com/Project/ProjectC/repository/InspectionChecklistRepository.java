package com.Project.ProjectC.repository;

import com.Project.ProjectC.entity.InspectionChecklist;

import jakarta.persistence.LockModeType;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.List;

public interface InspectionChecklistRepository extends JpaRepository<InspectionChecklist, Long> {
    Optional<InspectionChecklist> findDetailedById(Long id);

    @Query("""
            select c from InspectionChecklist c
            where c.inspections.id = :inspectionId and c.status = 'active'
            order by c.id asc
            """)
    List<InspectionChecklist> findActiveByInspectionId(
            @Param("inspectionId") Long inspectionId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select c from InspectionChecklist c where c.id = :id")
    Optional<InspectionChecklist> findForUpdate(@Param("id") Long id);

    @Query(
            """
            select c from InspectionChecklist c
            where (:status is null or c.status = :status)
            """)
    Page<InspectionChecklist> search(
            @Param("status") String status,
            Pageable pageable);

}
