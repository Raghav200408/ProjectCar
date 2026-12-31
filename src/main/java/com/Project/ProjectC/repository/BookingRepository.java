package com.Project.ProjectC.repository;

import com.Project.ProjectC.entity.Booking;
import jakarta.persistence.LockModeType;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

public interface BookingRepository extends JpaRepository<Booking, Long> {
    boolean existsByVehicle_Id(Long vehicleId);
    boolean existsByIdAndCustomer_Id(Long id, Long customerId);

    @EntityGraph(
            attributePaths = {
                "customer",
                "vehicle",
                "serviceCatalog",
                "serviceItem",
                "serviceSelections",
                "serviceSelections.serviceCatalog",
                "serviceSelections.serviceItem"
            })
    Optional<Booking> findDetailedById(Long id);

    boolean existsByBookingReference(String bookingReference);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @EntityGraph(
            attributePaths = {
                "customer",
                "vehicle",
                "serviceCatalog",
                "serviceItem",
                "serviceSelections",
                "serviceSelections.serviceCatalog",
                "serviceSelections.serviceItem"
            })
    @Query("select b from Booking b where b.id = :id")
    Optional<Booking> findForUpdate(@Param("id") Long id);

    @Query(
            value =
                    """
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
                         or b.status = any(string_to_array(cast(:status as varchar), ','))
                         or ('rescheduled' = any(string_to_array(cast(:status as varchar), ','))
                             and b.rescheduled_at is not null))
                    and (cast(:dateView as varchar) is null
                         or (cast(:dateView as varchar) = 'today' and b.preferred_date = current_date and b.status not in ('cancelled', 'rejected'))
                         or (cast(:dateView as varchar) = 'upcoming' and b.preferred_date >= current_date and b.status in ('confirmed', 'assigned', 'in_progress', 'paused', 'waiting_for_parts', 'all_parts_arrived'))
                         or (cast(:dateView as varchar) = 'overdue' and b.preferred_date < current_date and b.status in ('assigned', 'in_progress', 'paused', 'waiting_for_parts', 'all_parts_arrived')))
                    and (cast(:query as varchar) is null
                         or strpos(lower(b.booking_reference), lower(cast(:query as varchar))) > 0
                         or exists (
                            select 1 from users customer
                            where customer.id = b.customer_id
                              and strpos(lower(concat_ws(chr(10),
                                  concat_ws(' ', customer.first_name, customer.last_name),
                                  customer.phone)), lower(cast(:query as varchar))) > 0)
                         or exists (
                            select 1 from vehicles vehicle
                            where vehicle.id = b.vehicle_id
                              and strpos(lower(concat_ws(chr(10),
                                  concat_ws(' ', vehicle.make, vehicle.model),
                                  vehicle.registration_number)), lower(cast(:query as varchar))) > 0)
                         or exists (
                            select 1 from service_catalogs catalog
                            where (catalog.id = b.service_catalog_id or catalog.id in (
                                select selection.service_catalog_id from booking_service_selections selection
                                where selection.booking_id = b.id))
                              and strpos(lower(catalog.name), lower(cast(:query as varchar))) > 0)
                         or exists (
                            select 1 from services service
                            where (service.id = b.service_id or service.id in (
                                select selection.service_id from booking_service_selections selection
                                where selection.booking_id = b.id))
                              and strpos(lower(service.name), lower(cast(:query as varchar))) > 0))
                    order by abs(extract(epoch from (
                        (b.preferred_date + case lower(b.preferred_time)
                            when 'morning' then time '09:00'
                            when 'afternoon' then time '13:00'
                            when 'evening' then time '17:00'
                            when 'no_preference' then time '12:00'
                            else to_timestamp(b.preferred_time, 'HH12:MI AM')::time
                        end)
                        - (current_timestamp at time zone 'Asia/Kolkata')
                    ))) asc, b.preferred_date asc, b.id asc
                    """,
            countQuery =
                    """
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
                         or b.status = any(string_to_array(cast(:status as varchar), ','))
                         or ('rescheduled' = any(string_to_array(cast(:status as varchar), ','))
                             and b.rescheduled_at is not null))
                    and (cast(:dateView as varchar) is null
                         or (cast(:dateView as varchar) = 'today' and b.preferred_date = current_date and b.status not in ('cancelled', 'rejected'))
                         or (cast(:dateView as varchar) = 'upcoming' and b.preferred_date >= current_date and b.status in ('confirmed', 'assigned', 'in_progress', 'paused', 'waiting_for_parts', 'all_parts_arrived'))
                         or (cast(:dateView as varchar) = 'overdue' and b.preferred_date < current_date and b.status in ('assigned', 'in_progress', 'paused', 'waiting_for_parts', 'all_parts_arrived')))
                    and (cast(:query as varchar) is null
                         or strpos(lower(b.booking_reference), lower(cast(:query as varchar))) > 0
                         or exists (
                            select 1 from users customer
                            where customer.id = b.customer_id
                              and strpos(lower(concat_ws(chr(10),
                                  concat_ws(' ', customer.first_name, customer.last_name),
                                  customer.phone)), lower(cast(:query as varchar))) > 0)
                         or exists (
                            select 1 from vehicles vehicle
                            where vehicle.id = b.vehicle_id
                              and strpos(lower(concat_ws(chr(10),
                                  concat_ws(' ', vehicle.make, vehicle.model),
                                  vehicle.registration_number)), lower(cast(:query as varchar))) > 0)
                         or exists (
                            select 1 from service_catalogs catalog
                            where (catalog.id = b.service_catalog_id or catalog.id in (
                                select selection.service_catalog_id from booking_service_selections selection
                                where selection.booking_id = b.id))
                              and strpos(lower(catalog.name), lower(cast(:query as varchar))) > 0)
                         or exists (
                            select 1 from services service
                            where (service.id = b.service_id or service.id in (
                                select selection.service_id from booking_service_selections selection
                                where selection.booking_id = b.id))
                              and strpos(lower(service.name), lower(cast(:query as varchar))) > 0))
                    """,
            nativeQuery = true)
    Page<Booking> search(
            @Param("customerId") Long customerId,
            @Param("vehicleId") Long vehicleId,
            @Param("catalogId") Long catalogId,
            @Param("serviceId") Long serviceId,
            @Param("status") String status,
            @Param("dateView") String dateView,
            @Param("query") String query,
            Pageable pageable);

    // Loads the related records of one page of bookings in one query.
    @EntityGraph(
            attributePaths = {
                "customer",
                "vehicle",
                "serviceCatalog",
                "serviceItem",
                "serviceSelections",
                "serviceSelections.serviceCatalog",
                "serviceSelections.serviceItem"
            })
    java.util.List<Booking> findDetailedByIdIn(java.util.Collection<Long> ids);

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
    @Query(
            "select b from Booking b where b.preferredDate = :date and b.status not in :closed order by b.id")
    java.util.List<Booking> findOpenOnDate(
            @Param("date") java.time.LocalDate date,
            @Param("closed") java.util.Collection<String> closed);

    @Query(
            "select b.preferredDate, count(b) from Booking b"
                    + " where b.preferredDate in :dates and b.status not in :closed group by b.preferredDate")
    java.util.List<Object[]> countOpenByDates(
            @Param("dates") java.util.Collection<java.time.LocalDate> dates,
            @Param("closed") java.util.Collection<String> closed);
}
