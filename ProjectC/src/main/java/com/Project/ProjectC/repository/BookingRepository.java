package com.Project.ProjectC.repository;

import com.Project.ProjectC.entity.Booking;

import jakarta.persistence.LockModeType;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface BookingRepository extends JpaRepository<Booking, Long> {
    @EntityGraph(attributePaths = {"customer", "vehicle", "serviceCatalog", "serviceItem"})
    @Query("""
        select b from Booking b where b.status in ('confirmed', 'assigned')
        and b.customer.deletedAt is null and b.customer.status = 'active'
        and b.vehicle.deletedAt is null and b.vehicle.status = 'active'
        and not exists (select j.id from WorkshopJob j where j.booking.id = b.id)
        and (lower(b.bookingReference) like :pattern
            or lower(concat(concat(b.customer.firstName, ' '), coalesce(b.customer.lastName, ''))) like :pattern
            or lower(concat(concat(b.vehicle.make, ' '), b.vehicle.model)) like :pattern
            or lower(coalesce(b.vehicle.registrationNumber, '')) like :pattern)
        """)
    Page<Booking> findEligibleWorkshopBookings(@Param("pattern") String pattern, Pageable pageable);

    @EntityGraph(attributePaths = {"customer", "vehicle", "serviceCatalog", "serviceItem"})
    Optional<Booking> findDetailedById(Long id);

    boolean existsByBookingReference(String bookingReference);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @EntityGraph(attributePaths = {"customer", "vehicle", "serviceCatalog", "serviceItem"})
    @Query("select b from Booking b where b.id = :id")
    Optional<Booking> findForUpdate(@Param("id") Long id);

    @EntityGraph(attributePaths = {"customer", "vehicle", "serviceCatalog", "serviceItem"})
    @Query(
            """
            select b from Booking b
            where (:customerId is null or b.customer.id = :customerId)
            and (:vehicleId is null or b.vehicle.id = :vehicleId)
            and (:catalogId is null or b.serviceCatalog.id = :catalogId)
            and (:serviceId is null or b.serviceItem.id = :serviceId)
            and (:status is null or b.status = :status or (:status = 'rescheduled' and b.rescheduledAt is not null))
            """)
    Page<Booking> search(
            @Param("customerId") Long customerId,
            @Param("vehicleId") Long vehicleId,
            @Param("catalogId") Long catalogId,
            @Param("serviceId") Long serviceId,
            @Param("status") String status,
            Pageable pageable);
}
