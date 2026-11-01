package com.Project.ProjectC.repository;

import com.Project.ProjectC.entity.ServiceItem;

import jakarta.persistence.LockModeType;

import org.springframework.data.domain.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.time.OffsetDateTime;

public interface ServiceItemRepository extends JpaRepository<ServiceItem, Long> {
    @Modifying
    @Query("update ServiceItem s set s.status = 'inactive', s.deletedAt = :deletedAt where s.serviceCatalog.id = :catalogId and s.deletedAt is null")
    int softDeleteByCatalogId(@Param("catalogId") Long catalogId, @Param("deletedAt") OffsetDateTime deletedAt);
    @EntityGraph(attributePaths = "serviceCatalog")
    Optional<ServiceItem> findByIdAndDeletedAtIsNull(Long id);

    boolean existsByServiceCatalog_IdAndNameIgnoreCaseAndDeletedAtIsNull(
            Long catalogId, String name);

    boolean existsByServiceCatalog_IdAndNameIgnoreCaseAndDeletedAtIsNullAndIdNot(
            Long catalogId, String name, Long id);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select s from ServiceItem s where s.id = :id and s.deletedAt is null")
    Optional<ServiceItem> findForUpdate(@Param("id") Long id);
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select s from ServiceItem s join fetch s.serviceCatalog where s.id = :id")
    Optional<ServiceItem> findForRestore(@Param("id") Long id);

    @EntityGraph(attributePaths = "serviceCatalog")
    @Query(
            """
            select s from ServiceItem s where s.deletedAt is null and s.serviceCatalog.deletedAt is null
            and (:catalogId is null or s.serviceCatalog.id = :catalogId)
            and (:status is null or s.status = :status)
            and (:bookable is null or s.individuallyBookable = :bookable)
            """)
    Page<ServiceItem> search(
            @Param("catalogId") Long catalogId,
            @Param("status") String status,
            @Param("bookable") Boolean bookable,
            Pageable pageable);
    @EntityGraph(attributePaths = "serviceCatalog")
    @Query("select s from ServiceItem s order by s.id asc")
    Page<ServiceItem> findAllForManagement(Pageable pageable);
}
