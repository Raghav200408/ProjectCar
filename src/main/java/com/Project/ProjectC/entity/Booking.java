package com.Project.ProjectC.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.AssertTrue;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Entity
@Table(name = "bookings")
@Getter
@Setter
public class Booking {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "booking_reference", nullable = false, unique = true, length = 30)
    private String bookingReference;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id", nullable = false)
    private User customer;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "vehicle_id", nullable = false)
    private Vehicle vehicle;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "service_catalog_id")
    private ServiceCatalog serviceCatalog;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "service_id")
    private ServiceItem serviceItem;

    @OneToMany(mappedBy = "booking", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("id ASC")
    private List<BookingServiceSelection> serviceSelections = new ArrayList<>();

    @Column(name = "preferred_date", nullable = false)
    private LocalDate preferredDate;

    @Column(name = "preferred_time", nullable = false, length = 20)
    private String preferredTime;

    private OffsetDateTime rescheduledAt;
    private OffsetDateTime previousScheduledAt;
    @Column(columnDefinition = "text")
    private String rescheduleReason;

    @Column(name = "preferred_contact_method", nullable = false, length = 20)
    private String preferredContactMethod;

    @Column(name = "customer_notes", columnDefinition = "text")
    private String customerNotes;

    @Column(name = "manager_notes", columnDefinition = "text")
    private String managerNotes;

    // Service location (where the customer wants the work done). The customer gives it when booking.
    // Latitude and longitude come from the map pin; they are empty when the address was typed by hand.
    // Bookings made before this change have no location.
    @Column(name = "service_address", length = 500)
    private String serviceAddress;

    @Column(name = "address_details", length = 200)
    private String addressDetails;

    @Column(length = 200)
    private String landmark;

    private Double latitude;
    private Double longitude;

    @Column(name = "place_id", length = 300)
    private String placeId;

    @Column(name = "pause_reason", columnDefinition = "text")
    private String pauseReason;

    @Column(name = "booking_price", precision = 12, scale = 2)
    private BigDecimal bookingPrice;

    @Column(nullable = false, length = 3, columnDefinition = "char(3)")
    private String currency = "INR";

    @Column(nullable = false, length = 20)
    private String status = "requested";

    @Column(name = "created_at", nullable = false, updatable = false)
    private OffsetDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private OffsetDateTime updatedAt;

    @Column(name = "cancelled_at")
    private OffsetDateTime cancelledAt;

    @Column(name = "cancelled_by", length = 100)
    private String cancelledBy;

    @Column(name = "cancellation_reason", columnDefinition = "text")
    private String cancellationReason;

    @Column(name = "completed_at")
    private OffsetDateTime completedAt;

    // Set when the technician selects Start Job (first start of the current technician).
    @Column(name = "started_at")
    private OffsetDateTime startedAt;

    @AssertTrue(message = "Select either a service catalog or an individual service, not both")
    public boolean isServiceSelectionValid() {
        return (serviceCatalog == null) != (serviceItem == null);
    }

    public void addServiceSelection(BookingServiceSelection selection) {
        selection.setBooking(this);
        serviceSelections.add(selection);
    }

    public String getServiceDisplayName() {
        if (!serviceSelections.isEmpty()) {
            return serviceSelections.stream()
                    .map(BookingServiceSelection::getName)
                    .collect(Collectors.joining(", "));
        }
        if (serviceCatalog != null) return serviceCatalog.getName();
        return serviceItem == null ? "Service" : serviceItem.getName();
    }

    @PrePersist
    void onCreate() {
        createdAt = updatedAt = OffsetDateTime.now();
    }

    @PreUpdate
    void onUpdate() {
        updatedAt = OffsetDateTime.now();
    }
}
