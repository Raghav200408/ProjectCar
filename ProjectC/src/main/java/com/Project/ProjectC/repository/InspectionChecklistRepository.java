package com.Project.ProjectC.repository;

import com.Project.ProjectC.entity.InspectionChecklist;

import jakarta.persistence.LockModeType;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface InspectionChecklistRepository extends JpaRepository<InspectionChecklist, Long> {
    @EntityGraph(attributePaths = "serviceCatalog")
    Optional<InspectionChecklist> findDetailedById(Long id);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @EntityGraph(attributePaths = "serviceCatalog")
    @Query("select c from InspectionChecklist c where c.id = :id")
    Optional<InspectionChecklist> findForUpdate(@Param("id") Long id);

    @EntityGraph(attributePaths = "serviceCatalog")
    @Query(
            """
            select c from InspectionChecklist c
            where (:catalogId is null or c.serviceCatalog.id = :catalogId)
            and (:status is null or c.status = :status)
            """)
    Page<InspectionChecklist> search(
            @Param("catalogId") Long catalogId,
            @Param("status") String status,
            Pageable pageable);

    @EntityGraph(attributePaths = {"serviceCatalog", "service"})
    @Query("select c from InspectionChecklist c where c.serviceCatalog.id = :catalogId and c.status = 'active' order by c.id asc")
    java.util.List<InspectionChecklist> findActiveByCatalogId(@Param("catalogId") Long catalogId);

    @EntityGraph(attributePaths = {"serviceCatalog", "service"})
    @Query("select c from InspectionChecklist c where c.service.id = :serviceId and c.status = 'active' order by c.id asc")
    java.util.List<InspectionChecklist> findActiveByServiceId(@Param("serviceId") Long serviceId);
}
