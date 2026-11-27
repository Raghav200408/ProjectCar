package com.Project.ProjectC.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Entity
@Table(
        name = "booking_inspection_measurements",
        uniqueConstraints = @UniqueConstraint(
                name = "booking_inspection_measurement_reason_unique",
                columnNames = {"booking_inspection_id", "checklist_item_reason_id"}))
@Getter
@Setter
public class BookingInspectionMeasurement {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "booking_inspection_id", nullable = false)
    private BookingInspection bookingInspection;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "checklist_item_reason_id", nullable = false)
    private InspectionChecklistItemReason checklistItemReason;

    @Column(name = "measurement_value", nullable = false, precision = 12, scale = 3)
    private BigDecimal measurementValue;

    @Column(name = "measurement_unit", nullable = false, length = 30)
    private String measurementUnit;
}
