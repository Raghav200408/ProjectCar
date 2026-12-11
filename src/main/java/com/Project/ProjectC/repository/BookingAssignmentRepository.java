package com.Project.ProjectC.repository;

import com.Project.ProjectC.entity.BookingAssignment;

import jakarta.persistence.LockModeType;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface BookingAssignmentRepository
        extends JpaRepository<BookingAssignment, Long>, JpaSpecificationExecutor<BookingAssignment> {
    @EntityGraph(attributePaths = {"technicianProfile", "technicianProfile.user"})
    List<BookingAssignment> findByBooking_IdOrderByAssignedAtDesc(Long bookingId);
    @EntityGraph(attributePaths = {"booking", "technicianProfile", "technicianProfile.user"})
    java.util.List<BookingAssignment> findByBooking_IdInAndStatusIn(
            java.util.Collection<Long> bookingIds, java.util.Collection<String> statuses);

    @EntityGraph(attributePaths = {"booking", "technicianProfile", "assignedByManager"})
    Optional<BookingAssignment> findDetailedById(Long id);

    @EntityGraph(attributePaths = {"booking", "technicianProfile", "assignedByManager"})
    Optional<BookingAssignment> findFirstByBooking_IdOrderByAssignedAtDesc(Long bookingId);

    boolean existsByBooking_IdAndTechnicianProfile_Id(Long bookingId, Long technicianProfileId);

    Optional<List<BookingAssignment>> findByTechnicianProfile_Id(Long id);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @EntityGraph(attributePaths = {"technicianProfile"})
    @Query("select a from BookingAssignment a where a.booking.id = :bookingId")
    List<BookingAssignment> findAllForUpdateByBookingId(@Param("bookingId") Long bookingId);
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @EntityGraph(attributePaths = {"booking", "technicianProfile", "assignedByManager"})
    @Query("select a from BookingAssignment a where a.id = :id")
    Optional<BookingAssignment> findForUpdate(@Param("id") Long id);

    @EntityGraph(attributePaths = {"booking", "technicianProfile", "assignedByManager"})
    @Query(
            """
            select a from BookingAssignment a
            where (:bookingId is null or a.booking.id = :bookingId)
            and (:technicianId is null or a.technicianProfile.id = :technicianId)
            and (:managerId is null or a.assignedByManager.id = :managerId)
            and (:status is null or a.status = :status)
            """)
    Page<BookingAssignment> search(
            @Param("bookingId") Long bookingId,
            @Param("technicianId") Long technicianId,
            @Param("managerId") Long managerId,
            @Param("status") String status,
            Pageable pageable);

}
