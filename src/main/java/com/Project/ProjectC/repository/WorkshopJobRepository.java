package com.Project.ProjectC.repository;

import com.Project.ProjectC.entity.WorkshopJob;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.repository.*;

public interface WorkshopJobRepository extends JpaRepository<WorkshopJob, Long> {
    @Lock(jakarta.persistence.LockModeType.PESSIMISTIC_WRITE)
    @Query("select j from WorkshopJob j where j.id = :id")
    java.util.Optional<WorkshopJob> findForUpdate(@org.springframework.data.repository.query.Param("id") Long id);
    boolean existsByBooking_Id(Long bookingId);
    java.util.Optional<WorkshopJob> findByBooking_Id(Long bookingId);
    @EntityGraph(attributePaths = {"booking", "booking.customer", "booking.vehicle", "booking.serviceCatalog", "booking.serviceItem"})
    java.util.Optional<WorkshopJob> findDetailedById(Long id);
    @EntityGraph(attributePaths = {"booking", "booking.customer", "booking.vehicle", "booking.serviceCatalog", "booking.serviceItem"})
    Page<WorkshopJob> findByStageAndStatus(String stage, String status, Pageable pageable);
}
