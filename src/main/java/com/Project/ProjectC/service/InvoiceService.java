package com.Project.ProjectC.service;

import com.Project.ProjectC.entity.Booking;
import com.Project.ProjectC.entity.BookingPart;
import com.Project.ProjectC.entity.Invoice;
import com.Project.ProjectC.model.InvoiceResponseDTO;
import com.Project.ProjectC.repository.BookingPartRepository;
import com.Project.ProjectC.repository.BookingRepository;
import com.Project.ProjectC.repository.InvoiceRepository;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class InvoiceService {
    private final InvoiceRepository invoices;
    private final BookingRepository bookings;
    private final BookingPartRepository parts;

    @Transactional
    public InvoiceResponseDTO draftForBooking(Long bookingId) {
        return invoices.findByBooking_IdOrderByIdAsc(bookingId).stream()
                .filter(invoice -> "draft".equals(invoice.getStatus()))
                .findFirst().map(InvoiceResponseDTO::new).orElseGet(() -> createDraft(bookingId));
    }

    @Transactional
    public InvoiceResponseDTO addApprovedPart(Long bookingId, Long partId) {
        BookingPart part = parts.findById(partId)
                .orElseThrow(() -> error(HttpStatus.NOT_FOUND, "Part not found."));
        if (!part.getBooking().getId().equals(bookingId))
            throw error(HttpStatus.BAD_REQUEST, "Part does not belong to this booking.");
        if (!"approved".equals(part.getCustomerApproval()) || "cancelled".equals(part.getStatus()))
            throw error(HttpStatus.CONFLICT, "Customer approval is required before adding this part to an invoice.");
        List<Invoice> bookingInvoices = invoices.findByBooking_IdOrderByIdAsc(bookingId);
        for (Invoice existing : bookingInvoices) {
            if (hasPartLine(existing, partId))
                throw error(HttpStatus.CONFLICT, "This part is already on an invoice.");
        }
        Invoice invoice = bookingInvoices.stream().filter(row -> "draft".equals(row.getStatus()))
                .findFirst().orElseThrow(() -> error(HttpStatus.CONFLICT, "Create an invoice draft first."));
        Map<String, Object> document = new LinkedHashMap<>(invoice.getDocument());
        List<Map<String, Object>> lines = copyLines(document.get("lines"));
        Map<String, Object> line = new LinkedHashMap<>();
        line.put("kind", "part");
        line.put("bookingPartId", partId);
        line.put("description", part.getName());
        line.put("qty", part.getQuantity());
        line.put("rate", part.getUnitPrice());
        line.put("discount", 0);
        lines.add(line);
        document.put("lines", lines);
        calculate(invoice, document);
        return new InvoiceResponseDTO(invoices.saveAndFlush(invoice));
    }

    private boolean hasPartLine(Invoice invoice, Long partId) {
        return copyLines(invoice.getDocument().get("lines")).stream()
                .anyMatch(line -> String.valueOf(partId).equals(String.valueOf(line.get("bookingPartId"))));
    }

    private List<Map<String, Object>> copyLines(Object storedLines) {
        List<Map<String, Object>> lines = new ArrayList<>();
        if (storedLines instanceof List<?> stored) for (Object entry : stored) {
            if (entry instanceof Map<?, ?> values) {
                Map<String, Object> copy = new LinkedHashMap<>();
                values.forEach((key, value) -> copy.put(String.valueOf(key), value));
                lines.add(copy);
            }
        }
        return lines;
    }

    @Transactional(readOnly = true)
    public List<InvoiceResponseDTO> forBooking(Long bookingId) {
        if (!bookings.existsById(bookingId)) throw error(HttpStatus.NOT_FOUND, "Booking not found.");
        return invoices.findByBooking_IdOrderByIdAsc(bookingId).stream()
                .map(InvoiceResponseDTO::new).toList();
    }

    @Transactional
    public InvoiceResponseDTO newDraft(Long bookingId) {
        Booking booking = bookings.findForUpdate(bookingId)
                .orElseThrow(() -> error(HttpStatus.NOT_FOUND, "Booking not found."));
        if (invoices.findByBooking_IdOrderByIdAsc(bookingId).stream()
                .anyMatch(invoice -> "draft".equals(invoice.getStatus()))) {
            throw error(HttpStatus.CONFLICT, "Finalize the current draft before creating another invoice.");
        }
        return createDraft(booking);
    }

    private InvoiceResponseDTO syncNewParts(Invoice invoice) {
        if (!"draft".equals(invoice.getStatus())
                || !invoice.getInvoiceNumber().equals("INV-" + invoice.getBooking().getBookingReference())) {
            return new InvoiceResponseDTO(invoice);
        }
        List<Map<String, Object>> lines = new ArrayList<>();
        Object storedLines = invoice.getDocument().get("lines");
        if (storedLines instanceof List<?> stored) {
            for (Object line : stored) {
                if (line instanceof Map<?, ?> values) {
                    Map<String, Object> copy = new LinkedHashMap<>();
                    values.forEach((key, value) -> copy.put(String.valueOf(key), value));
                    lines.add(copy);
                }
            }
        }
        boolean changed = false;
        for (BookingPart part : parts.findByBooking_IdOrderByCreatedAtAsc(invoice.getBooking().getId())) {
            if (!"approved".equals(part.getCustomerApproval())) continue;
            if (lines.stream().anyMatch(line -> String.valueOf(part.getId()).equals(String.valueOf(line.get("bookingPartId"))))) continue;
            Map<String, Object> line = new LinkedHashMap<>();
            line.put("kind", "part");
            line.put("bookingPartId", part.getId());
            line.put("description", part.getName());
            line.put("qty", part.getQuantity());
            line.put("rate", part.getUnitPrice());
            line.put("discount", 0);
            lines.add(line);
            changed = true;
        }
        if (changed) {
            Map<String, Object> document = new LinkedHashMap<>(invoice.getDocument());
            document.put("lines", lines);
            calculate(invoice, document);
            invoices.saveAndFlush(invoice);
        }
        return new InvoiceResponseDTO(invoice);
    }

    private InvoiceResponseDTO createDraft(Long bookingId) {
        Booking booking = bookings.findDetailedById(bookingId)
                .orElseThrow(() -> error(HttpStatus.NOT_FOUND, "Booking not found."));
        return createDraft(booking);
    }

    private InvoiceResponseDTO createDraft(Booking booking) {
        Long bookingId = booking.getId();
        Invoice invoice = new Invoice();
        invoice.setBooking(booking);
        int sequence = invoices.findByBooking_IdOrderByIdAsc(bookingId).size() + 1;
        invoice.setInvoiceNumber("INV-" + booking.getBookingReference()
                + (sequence == 1 ? "" : "-" + sequence));
        invoice.setCurrency(booking.getCurrency());
        Map<String, Object> document = new LinkedHashMap<>();
        document.put("invoiceDate", LocalDate.now(ZoneId.of("Asia/Kolkata")).toString());
        document.put("workshopName", "AutoCare");
        document.put("customerName", booking.getCustomer().getFirstName() + " "
                + (booking.getCustomer().getLastName() == null ? "" : booking.getCustomer().getLastName()));
        document.put("customerPhone", booking.getCustomer().getPhone());
        document.put("vehicleRegistration", booking.getVehicle().getRegistrationNumber());
        document.put("vehicleName", booking.getVehicle().getMake() + " " + booking.getVehicle().getModel());
        document.put("vin", booking.getVehicle().getVin());
        document.put("bookingReference", booking.getBookingReference());
        document.put("paymentStatus", "Pending");
        document.put("paymentMode", "UPI");
        document.put("cgst", 9);
        document.put("sgst", 9);
        List<Map<String, Object>> lines = new ArrayList<>();
        if (sequence > 1) {
            lines.add(serviceLine("Additional service", BigDecimal.ZERO));
        } else if (booking.getServiceSelections().isEmpty()) {
            lines.add(serviceLine(
                    booking.getServiceDisplayName(), booking.getBookingPrice()));
        } else {
            booking.getServiceSelections().forEach(selection ->
                    lines.add(serviceLine(selection.getName(), selection.getPrice())));
        }
        document.put("lines", lines);
        calculate(invoice, document);
        return new InvoiceResponseDTO(invoices.saveAndFlush(invoice));
    }

    private Map<String, Object> serviceLine(String description, BigDecimal rate) {
        Map<String, Object> line = new LinkedHashMap<>();
        line.put("description", description);
        line.put("kind", "service");
        line.put("qty", 1);
        line.put("rate", rate == null ? BigDecimal.ZERO : rate);
        line.put("discount", 0);
        return line;
    }

    @Transactional
    public InvoiceResponseDTO saveDraft(Long id, Map<String, Object> document) {
        Invoice invoice = invoices.findLockedById(id)
                .orElseThrow(() -> error(HttpStatus.NOT_FOUND, "Invoice not found."));
        if (!"draft".equals(invoice.getStatus())) throw error(HttpStatus.CONFLICT, "Final invoice cannot be edited.");
        calculate(invoice, document);
        return new InvoiceResponseDTO(invoices.saveAndFlush(invoice));
    }

    @Transactional
    public InvoiceResponseDTO finalizeInvoice(Long id) {
        Invoice invoice = invoices.findLockedById(id)
                .orElseThrow(() -> error(HttpStatus.NOT_FOUND, "Invoice not found."));
        if (!"draft".equals(invoice.getStatus())) throw error(HttpStatus.CONFLICT, "Invoice is already final.");
        calculate(invoice, invoice.getDocument());
        invoice.setStatus("final");
        invoice.setFinalizedAt(OffsetDateTime.now());
        return new InvoiceResponseDTO(invoices.saveAndFlush(invoice));
    }

    @Transactional(readOnly = true)
    public List<InvoiceResponseDTO> mine(Long customerId) {
        return invoices.findByBooking_Customer_IdAndStatusOrderByCreatedAtDesc(customerId, "final")
                .stream().map(InvoiceResponseDTO::new).toList();
    }

    @Transactional(readOnly = true)
    public InvoiceResponseDTO get(Long id, Long userId, boolean manager) {
        Invoice invoice = invoices.findById(id)
                .orElseThrow(() -> error(HttpStatus.NOT_FOUND, "Invoice not found."));
        if (!manager && (!"final".equals(invoice.getStatus())
                || !invoice.getBooking().getCustomer().getId().equals(userId))) {
            throw error(HttpStatus.NOT_FOUND, "Invoice not found.");
        }
        return new InvoiceResponseDTO(invoice);
    }

    private void calculate(Invoice invoice, Map<String, Object> document) {
        if (document == null || !(document.get("lines") instanceof List<?> rawLines)
                || rawLines.isEmpty() || rawLines.size() > 100) {
            throw error(HttpStatus.BAD_REQUEST, "Invoice needs 1 to 100 lines.");
        }
        BigDecimal subtotal = BigDecimal.ZERO;
        for (Object raw : rawLines) {
            if (!(raw instanceof Map<?, ?> line) || !(line.get("description") instanceof String description)
                    || description.isBlank() || description.length() > 500) {
                throw error(HttpStatus.BAD_REQUEST, "Each invoice line needs a description.");
            }
            BigDecimal qty = decimal(line.get("qty"), "quantity");
            BigDecimal rate = decimal(line.get("rate"), "rate");
            BigDecimal discount = decimal(line.get("discount"), "discount");
            if (qty.signum() <= 0 || rate.signum() < 0 || discount.signum() < 0
                    || discount.compareTo(qty.multiply(rate)) > 0) {
                throw error(HttpStatus.BAD_REQUEST, "Invoice line quantity, rate, or discount is invalid.");
            }
            subtotal = subtotal.add(qty.multiply(rate).subtract(discount));
        }
        BigDecimal cgst = decimal(document.getOrDefault("cgst", 0), "CGST");
        BigDecimal sgst = decimal(document.getOrDefault("sgst", 0), "SGST");
        if (cgst.signum() < 0 || cgst.compareTo(BigDecimal.valueOf(100)) > 0
                || sgst.signum() < 0 || sgst.compareTo(BigDecimal.valueOf(100)) > 0) {
            throw error(HttpStatus.BAD_REQUEST, "Tax rates must be between 0 and 100.");
        }
        invoice.setDocument(document);
        invoice.setSubtotal(subtotal.setScale(2, RoundingMode.HALF_UP));
        invoice.setCgstAmount(subtotal.multiply(cgst).divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP));
        invoice.setSgstAmount(subtotal.multiply(sgst).divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP));
        invoice.setGrandTotal(invoice.getSubtotal().add(invoice.getCgstAmount()).add(invoice.getSgstAmount()));
    }

    private BigDecimal decimal(Object raw, String field) {
        try { return new BigDecimal(String.valueOf(raw)); }
        catch (RuntimeException exception) { throw error(HttpStatus.BAD_REQUEST, "Invalid " + field + "."); }
    }

    private ResponseStatusException error(HttpStatus status, String message) {
        return new ResponseStatusException(status, message);
    }
}
