package com.Project.ProjectC.repository;

import com.Project.ProjectC.entity.ServiceCatalog;

import jakarta.persistence.LockModeType;

import org.springframework.data.domain.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface ServiceCatalogRepository extends JpaRepository<ServiceCatalog, Long> {
    Optional<ServiceCatalog> findByIdAndDeletedAtIsNull(Long id);

    boolean existsByNameIgnoreCaseAndDeletedAtIsNull(String name);

    boolean existsByNameIgnoreCaseAndDeletedAtIsNullAndIdNot(String name, Long id);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select c from ServiceCatalog c where c.id = :id and c.deletedAt is null")
    Optional<ServiceCatalog> findForUpdate(@Param("id") Long id);

    @Query(
            "select c from ServiceCatalog c where c.deletedAt is null and (:status is null or"
                + " c.status = :status)")
    Page<ServiceCatalog> search(@Param("status") String status, Pageable pageable);
    @Query("select c from ServiceCatalog c order by c.id asc")
    Page<ServiceCatalog> findAllForManagement(Pageable pageable);
}
