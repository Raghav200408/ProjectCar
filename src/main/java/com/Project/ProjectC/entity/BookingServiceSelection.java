package com.Project.ProjectC.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "booking_service_selections")
@Getter
@Setter
public class BookingServiceSelection {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "booking_id", nullable = false)
    private Booking booking;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "service_catalog_id")
    private ServiceCatalog serviceCatalog;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "service_id")
    private ServiceItem serviceItem;

    @Column(name = "price", nullable = false, precision = 12, scale = 2)
    private BigDecimal price;

    public String getName() {
        return serviceCatalog != null ? serviceCatalog.getName() : serviceItem.getName();
    }
}
