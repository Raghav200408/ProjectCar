package com.Project.ProjectC.repository;

import com.Project.ProjectC.entity.Vehicle;

import jakarta.persistence.LockModeType;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface VehicleRepository extends JpaRepository<Vehicle, Long> {
    @Query("select count(v) > 0 from Vehicle v where v.customer.id = :customerId and v.deletedAt is null and v.id <> :excludeId and upper(replace(v.registrationNumber, ' ', '')) = :registration")
    boolean existsDuplicateRegistration(@Param("customerId") Long customerId, @Param("excludeId") Long excludeId, @Param("registration") String registration);
    @Query("select count(v) > 0 from Vehicle v where v.customer.id = :customerId and v.deletedAt is null and v.id <> :excludeId and v.registrationNumber is null and lower(v.make) = :make and lower(v.model) = :model and v.manufacturingYear = :year")
    boolean existsDuplicateUnregistered(@Param("customerId") Long customerId, @Param("excludeId") Long excludeId, @Param("make") String make, @Param("model") String model, @Param("year") Short year);
    boolean existsByIdAndCustomer_Id(Long id, Long customerId);

    @EntityGraph(attributePaths = "customer")
    Optional<Vehicle> findByIdAndDeletedAtIsNull(Long id);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select v from Vehicle v where v.id = :id and v.deletedAt is null")
    Optional<Vehicle> findForUpdate(@Param("id") Long id);

    @EntityGraph(attributePaths = "customer")
    @Query(
            """
            select v from Vehicle v where v.deletedAt is null
            and v.customer.deletedAt is null
            and (:customerId is null or v.customer.id = :customerId)
            and (:status is null or v.status = :status)
            """)
    Page<Vehicle> search(
            @Param("customerId") Long customerId,
            @Param("status") String status,
            Pageable pageable);
}
