package com.Project.ProjectC.repository;

import com.Project.ProjectC.entity.BookingInspectionMeasurement;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface BookingInspectionMeasurementRepository
        extends JpaRepository<BookingInspectionMeasurement, Long> {

    boolean existsByChecklistItemReason_Id(Long reasonId);

    @Query("""
            select measurement from BookingInspectionMeasurement measurement
            where measurement.bookingInspection.id = :bookingInspectionId
            order by measurement.checklistItemReason.id asc
            """)
    List<BookingInspectionMeasurement> findForInspection(
            @Param("bookingInspectionId") Long bookingInspectionId);

    @Modifying
    @Query("delete from BookingInspectionMeasurement measurement "
            + "where measurement.bookingInspection.id = :bookingInspectionId")
    void deleteForInspection(@Param("bookingInspectionId") Long bookingInspectionId);
}
