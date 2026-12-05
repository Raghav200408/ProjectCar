package com.Project.ProjectC.repository;

import com.Project.ProjectC.entity.InspectionChecklist;
import jakarta.persistence.LockModeType;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface InspectionChecklistRepository extends JpaRepository<InspectionChecklist, Long> {
    @EntityGraph(attributePaths = "inspections")
    Optional<InspectionChecklist> findDetailedById(Long id);

    @Query("""
            select c from InspectionChecklist c
            where c.inspections.id = :inspectionId and c.status = 'active'
            order by c.id asc
            """)
    List<InspectionChecklist> findActiveByInspectionId(
            @Param("inspectionId") Long inspectionId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @EntityGraph(attributePaths = "inspections")
    @Query("select c from InspectionChecklist c where c.id = :id")
    Optional<InspectionChecklist> findForUpdate(@Param("id") Long id);

    @EntityGraph(attributePaths = "inspections")
    @Query("""
            select c from InspectionChecklist c
            where (:inspectionId is null or c.inspections.id = :inspectionId)
              and (:status is null or c.status = :status)
            """)
    Page<InspectionChecklist> search(
            @Param("inspectionId") Long inspectionId,
            @Param("status") String status,
            Pageable pageable);

    boolean existsByInspections_IdAndNameIgnoreCase(Long inspectionId, String name);

    boolean existsByInspections_IdAndNameIgnoreCaseAndIdNot(
            Long inspectionId, String name, Long id);
}
