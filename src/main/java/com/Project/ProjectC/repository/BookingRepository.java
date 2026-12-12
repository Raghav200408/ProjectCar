package com.Project.ProjectC.repository;

import com.Project.ProjectC.entity.Booking;

import jakarta.persistence.LockModeType;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface BookingRepository extends JpaRepository<Booking, Long> {
    @EntityGraph(attributePaths = {"customer", "vehicle", "serviceCatalog", "serviceItem",
            "serviceSelections", "serviceSelections.serviceCatalog", "serviceSelections.serviceItem"})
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

    @EntityGraph(attributePaths = {"customer", "vehicle", "serviceCatalog", "serviceItem",
            "serviceSelections", "serviceSelections.serviceCatalog", "serviceSelections.serviceItem"})
    Optional<Booking> findDetailedById(Long id);

    boolean existsByBookingReference(String bookingReference);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @EntityGraph(attributePaths = {"customer", "vehicle", "serviceCatalog", "serviceItem",
            "serviceSelections", "serviceSelections.serviceCatalog", "serviceSelections.serviceItem"})
    @Query("select b from Booking b where b.id = :id")
    Optional<Booking> findForUpdate(@Param("id") Long id);

    @Query(
            value = """
                    select b.* from bookings b
                    where (cast(:customerId as bigint) is null or b.customer_id = cast(:customerId as bigint))
                    and (cast(:vehicleId as bigint) is null or b.vehicle_id = cast(:vehicleId as bigint))
                    and (cast(:catalogId as bigint) is null or exists (
                        select 1 from booking_service_selections selection
                        where selection.booking_id = b.id
                          and selection.service_catalog_id = cast(:catalogId as bigint)))
                    and (cast(:serviceId as bigint) is null or exists (
                        select 1 from booking_service_selections selection
                        where selection.booking_id = b.id
                          and selection.service_id = cast(:serviceId as bigint)))
                    and (cast(:status as varchar) is null
                         or b.status = cast(:status as varchar)
                         or (cast(:status as varchar) = 'rescheduled' and b.rescheduled_at is not null))
                    order by abs(extract(epoch from (
                        (b.preferred_date + case lower(b.preferred_time)
                            when 'morning' then time '09:00'
                            when 'afternoon' then time '13:00'
                            when 'no_preference' then time '12:00'
                            else to_timestamp(b.preferred_time, 'HH12:MI AM')::time
                        end)
                        - (current_timestamp at time zone 'Asia/Kolkata')
                    ))) asc, b.preferred_date asc, b.id asc
                    """,
            countQuery = """
                    select count(*) from bookings b
                    where (cast(:customerId as bigint) is null or b.customer_id = cast(:customerId as bigint))
                    and (cast(:vehicleId as bigint) is null or b.vehicle_id = cast(:vehicleId as bigint))
                    and (cast(:catalogId as bigint) is null or exists (
                        select 1 from booking_service_selections selection
                        where selection.booking_id = b.id
                          and selection.service_catalog_id = cast(:catalogId as bigint)))
                    and (cast(:serviceId as bigint) is null or exists (
                        select 1 from booking_service_selections selection
                        where selection.booking_id = b.id
                          and selection.service_id = cast(:serviceId as bigint)))
                    and (cast(:status as varchar) is null
                         or b.status = cast(:status as varchar)
                         or (cast(:status as varchar) = 'rescheduled' and b.rescheduled_at is not null))
                    """,
            nativeQuery = true)
    Page<Booking> search(
            @Param("customerId") Long customerId,
            @Param("vehicleId") Long vehicleId,
            @Param("catalogId") Long catalogId,
            @Param("serviceId") Long serviceId,
            @Param("status") String status,
            Pageable pageable);

    // Technician schedule: open bookings in a date range that no technician holds.
    @EntityGraph(
            attributePaths = {
                "vehicle",
                "customer",
                "serviceItem",
                "serviceCatalog",
                "serviceSelections",
                "serviceSelections.serviceItem",
                "serviceSelections.serviceCatalog"
            })
    @Query(
            """
            select b from Booking b
            where b.preferredDate between :from and :to
            and b.status not in :closed
            and not exists (
                select 1 from BookingAssignment a
                where a.booking = b and a.status not in :ended)
            """)
    java.util.List<Booking> findUnassignedBetween(
            @Param("from") java.time.LocalDate from,
            @Param("to") java.time.LocalDate to,
            @Param("closed") java.util.Collection<String> closed,
            @Param("ended") java.util.Collection<String> ended);

    // Holidays: open bookings on one date, and counts per date.
    @EntityGraph(attributePaths = {"customer", "vehicle"})
    @Query("select b from Booking b where b.preferredDate = :date and b.status not in :closed order by b.id")
    java.util.List<Booking> findOpenOnDate(
            @Param("date") java.time.LocalDate date, @Param("closed") java.util.Collection<String> closed);

    @Query(
            "select b.preferredDate, count(b) from Booking b"
                    + " where b.preferredDate in :dates and b.status not in :closed group by b.preferredDate")
    java.util.List<Object[]> countOpenByDates(
            @Param("dates") java.util.Collection<java.time.LocalDate> dates,
            @Param("closed") java.util.Collection<String> closed);
}
