package com.Project.ProjectC.repository;

import com.Project.ProjectC.entity.Invoice;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import jakarta.persistence.LockModeType;

public interface InvoiceRepository extends JpaRepository<Invoice, Long> {
    @EntityGraph(attributePaths = "booking")
    List<Invoice> findByBooking_IdOrderByIdAsc(Long bookingId);
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select i from Invoice i where i.id = :id")
    Optional<Invoice> findLockedById(@Param("id") Long id);
    List<Invoice> findByBooking_Customer_IdAndStatusOrderByCreatedAtDesc(Long customerId, String status);
}
