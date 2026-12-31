package com.Project.ProjectC.service;

import com.Project.ProjectC.entity.User;
import com.Project.ProjectC.entity.Vehicle;
import com.Project.ProjectC.model.VehicleRequestDTO;
import com.Project.ProjectC.model.VehicleResponseDTO;
import com.Project.ProjectC.model.VehicleReportRequestDTO;
import com.Project.ProjectC.repository.UserRepository;
import com.Project.ProjectC.repository.BookingRepository;
import com.Project.ProjectC.repository.VehicleRepository;

import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.Locale;
import java.time.Year;
import java.time.OffsetDateTime;

@Service
@RequiredArgsConstructor
public class VehicleService {
    private final VehicleRepository vehicles;
    private final UserRepository users;
    private final BookingRepository bookings;

    @Transactional
    public VehicleResponseDTO createVehicle(VehicleRequestDTO request) {
        User customer = customer(request.getCustomerId());
        if (!"active".equals(customer.getStatus())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Customer account must be active to add a vehicle.");
        }
        Vehicle vehicle = new Vehicle();
        vehicle.setCustomer(customer);
        applyUpdates(vehicle, request);
        return new VehicleResponseDTO(vehicles.saveAndFlush(vehicle));
    }

    @Transactional(readOnly = true)
    public Page<VehicleResponseDTO> listVehicles(
            Long customerId, String status, int page, int size) {
        if (customerId != null) customer(customerId);
        return vehicles.search(
                        customerId, status, PageRequest.of(page, size, Sort.by("id").ascending()))
                .map(VehicleResponseDTO::new);
    }

    @Transactional(readOnly = true)
    public VehicleResponseDTO getVehicle(Long id) {
        Vehicle vehicle =
                vehicles.findByIdAndDeletedAtIsNull(id)
                        .orElseThrow(() -> notFound("Vehicle not found."));
        if (vehicle.getCustomer().getDeletedAt() != null) throw notFound("Vehicle not found.");
        return new VehicleResponseDTO(vehicle);
    }

    @Transactional
    public VehicleResponseDTO updateVehicle(Long id, VehicleRequestDTO request) {
        Vehicle vehicle =
                vehicles.findForUpdate(id).orElseThrow(() -> notFound("Vehicle not found."));
        if (!vehicle.getCustomer().getId().equals(request.getCustomerId())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Vehicle customer cannot be changed through this API.");
        }
        customer(request.getCustomerId());
        if (bookings.existsByVehicle_Id(id)) throw new ResponseStatusException(HttpStatus.CONFLICT, "Vehicle linked to a booking cannot be edited.");
        applyUpdates(vehicle, request);
        return new VehicleResponseDTO(vehicles.saveAndFlush(vehicle));
    }

    @Transactional
    public void deleteVehicle(Long id) {
        Vehicle vehicle = vehicles.findForUpdate(id).orElseThrow(() -> notFound("Vehicle not found."));
        if (bookings.existsByVehicle_Id(id)) throw new ResponseStatusException(HttpStatus.CONFLICT, "Vehicle linked to a booking cannot be deleted.");
        vehicle.setDeletedAt(OffsetDateTime.now());
        vehicles.save(vehicle);
    }

    @Transactional
    public VehicleResponseDTO saveVehicleReport(Long id, VehicleReportRequestDTO request) {
        Vehicle vehicle = vehicles.findForUpdate(id)
                .orElseThrow(() -> notFound("Vehicle not found."));
        String registrationNumber = clean(request.getRegistrationNumber());
        vehicle.setRegistrationNumber(registrationNumber == null
                ? null : registrationNumber.toUpperCase(Locale.ROOT));
        vehicle.setRegistrationRegion(clean(request.getRegistrationRegion()));
        vehicle.setMake(request.getMake().trim());
        vehicle.setModel(request.getModel().trim());
        vehicle.setManufacturingYear(request.getManufacturingYear());
        vehicle.setSeries(clean(request.getSeries()));
        vehicle.setVariant(clean(request.getVariant()));
        vehicle.setColour(clean(request.getColour()));
        vehicle.setVin(clean(request.getVin()));
        vehicle.setBuildDate(request.getBuildDate());
        vehicle.setEngine(clean(request.getEngine()));
        vehicle.setCylinders(request.getCylinders());
        vehicle.setCapacityCC(request.getCapacityCC());
        vehicle.setFuel(clean(request.getFuel()));
        vehicle.setTransmission(clean(request.getTransmission()));
        vehicle.setDriveType(clean(request.getDriveType()));
        vehicle.setBody(clean(request.getBody()));
        vehicle.setFrontRideHeightRhMm(request.getFrontRideHeightRhMm());
        vehicle.setFrontRideHeightLhMm(request.getFrontRideHeightLhMm());
        vehicle.setRearRideHeightRhMm(request.getRearRideHeightRhMm());
        vehicle.setRearRideHeightLhMm(request.getRearRideHeightLhMm());
        vehicle.setFrontTyreWidth(request.getFrontTyreWidth());
        vehicle.setFrontTyreProfile(request.getFrontTyreProfile());
        vehicle.setFrontRimSize(clean(request.getFrontRimSize()));
        vehicle.setFrontTyreLoadRating(request.getFrontTyreLoadRating());
        vehicle.setRearTyreWidth(request.getRearTyreWidth());
        vehicle.setRearTyreProfile(request.getRearTyreProfile());
        vehicle.setRearRimSize(clean(request.getRearRimSize()));
        vehicle.setRearTyreLoadRating(request.getRearTyreLoadRating());
        vehicle.setDescription(clean(request.getDescription()));
        return new VehicleResponseDTO(vehicles.saveAndFlush(vehicle));
    }

    private User customer(Long id) {
        User customer =
                users.findByIdAndDeletedAtIsNull(id)
                        .orElseThrow(() -> notFound("Customer not found."));
        if (!"customer".equals(customer.getRole().getName())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Vehicle owner must have the customer role.");
        }
        return customer;
    }

    private void applyUpdates(Vehicle vehicle, VehicleRequestDTO request) {
        int year = request.getManufacturingYear();
        if (year < Year.now().getValue() - 50 || year > Year.now().getValue() + 1) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Manufacturing year must be within the last 50 years or next year.");
        }
        String registrationNumber = clean(request.getRegistrationNumber());
        if (registrationNumber != null && vehicles.existsDuplicateRegistration(request.getCustomerId(), vehicle.getId() == null ? -1L : vehicle.getId(), registrationNumber.replace(" ", "").toUpperCase(Locale.ROOT))) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Registration number already exists for this customer.");
        }
        if (registrationNumber == null && vehicles.existsDuplicateUnregistered(request.getCustomerId(), vehicle.getId() == null ? -1L : vehicle.getId(), request.getMake().trim().toLowerCase(Locale.ROOT), request.getModel().trim().toLowerCase(Locale.ROOT), request.getManufacturingYear())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "This vehicle already exists for this customer.");
        }
        vehicle.setRegistrationNumber(
                registrationNumber == null ? null : registrationNumber.toUpperCase(Locale.ROOT));
        vehicle.setRegistrationRegion(clean(request.getRegistrationRegion()));
        vehicle.setMake(request.getMake().trim());
        vehicle.setModel(request.getModel().trim());
        vehicle.setManufacturingYear(request.getManufacturingYear());
        vehicle.setSeries(clean(request.getSeries()));
        vehicle.setVariant(clean(request.getVariant()));
        vehicle.setColour(clean(request.getColour()));
        vehicle.setFuel(clean(request.getFuel()));
        vehicle.setDriveType(clean(request.getDriveType()));
        vehicle.setTransmission(clean(request.getTransmission()));
        vehicle.setBody(clean(request.getBody()));
        vehicle.setCapacityCC(request.getCapacityCC());
        if (request.getImageBase64() != null && !request.getImageBase64().isBlank()) {
            requireValidVehicleImage(request.getImageBase64());
            vehicle.setImageBase64(request.getImageBase64().trim());
        }
        if (request.getStatus() != null) vehicle.setStatus(request.getStatus());
    }

    private void requireValidVehicleImage(String imageBase64) {
        if (imageBase64 == null || imageBase64.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Vehicle picture is required.");
        }
        String value = imageBase64.trim();
        if (!(value.startsWith("data:image/jpeg;base64,")
                || value.startsWith("data:image/png;base64,")
                || value.startsWith("data:image/webp;base64,"))) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Vehicle picture must be a JPEG, PNG, or WebP image.");
        }
    }

    private String clean(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }

    private ResponseStatusException notFound(String message) {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, message);
    }
}
