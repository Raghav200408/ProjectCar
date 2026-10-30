package com.Project.ProjectC.repository;

import com.Project.ProjectC.entity.InspectionEvidence;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface InspectionEvidenceRepository extends JpaRepository<InspectionEvidence, Long> {
    @EntityGraph(attributePaths = {"inspectionResult", "inspectionResult.bookingInspection", "uploadedBy"})
    Optional<InspectionEvidence> findDetailedById(Long id);

    @EntityGraph(attributePaths = {"inspectionResult", "inspectionResult.bookingInspection", "uploadedBy"})
    @Query(
            """
            select e from InspectionEvidence e
            where (:resultId is null or e.inspectionResult.id = :resultId)
            and (:fileType is null or e.fileType = :fileType)
            and (:uploadedBy is null or e.uploadedBy.id = :uploadedBy)
            """)
    Page<InspectionEvidence> search(
            @Param("resultId") Long resultId,
            @Param("fileType") String fileType,
            @Param("uploadedBy") Long uploadedBy,
            Pageable pageable);
}
