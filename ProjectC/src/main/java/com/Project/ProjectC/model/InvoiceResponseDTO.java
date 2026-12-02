package com.Project.ProjectC.model;

import com.Project.ProjectC.entity.Invoice;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.Map;

public record InvoiceResponseDTO(Long id, Long bookingId, String invoiceNumber, String status,
        Map<String, Object> document, BigDecimal subtotal, BigDecimal cgstAmount,
        BigDecimal sgstAmount, BigDecimal grandTotal, String currency,
        OffsetDateTime createdAt, OffsetDateTime updatedAt, OffsetDateTime finalizedAt) {
    public InvoiceResponseDTO(Invoice invoice) {
        this(invoice.getId(), invoice.getBooking().getId(), invoice.getInvoiceNumber(),
                invoice.getStatus(), invoice.getDocument(), invoice.getSubtotal(),
                invoice.getCgstAmount(), invoice.getSgstAmount(), invoice.getGrandTotal(),
                invoice.getCurrency(), invoice.getCreatedAt(), invoice.getUpdatedAt(), invoice.getFinalizedAt());
    }
}
