package com.vehiclerental.service;

import com.vehiclerental.dto.VehicleDTO;
import com.vehiclerental.dto.VehicleDeletionResponse;
import com.vehiclerental.model.Vehicle;
import com.vehiclerental.model.User;
import com.vehiclerental.model.Booking;
import com.vehiclerental.repository.VehicleRepository;
import com.vehiclerental.repository.UserRepository;
import com.vehiclerental.repository.BookingRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.time.LocalDate;
import java.time.LocalDateTime;
import org.springframework.lang.NonNull;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class VehicleService {
    @Autowired
    private VehicleRepository vehicleRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private BookingRepository bookingRepository;

    public List<VehicleDTO> getAllVehicles() {
        return vehicleRepository.findAll().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public Optional<VehicleDTO> getVehicleById(@NonNull Long id) {
        return vehicleRepository.findById(id).map(this::convertToDTO);
    }

    public List<VehicleDTO> getAvailableVehicles(@NonNull LocalDate startDate, @NonNull LocalDate endDate) {
        return vehicleRepository.findAvailableVehicles(startDate, endDate).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public List<VehicleDTO> getVehiclesByType(@NonNull String vehicleType) {
        return vehicleRepository.findByVehicleType(vehicleType).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    // Get vehicles by owner (admin)
    public List<VehicleDTO> getVehiclesByOwner(Long ownerId) {
        return vehicleRepository.findByOwnerId(ownerId).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public VehicleDTO addVehicle(VehicleDTO vehicleDTO) {
        Vehicle vehicle = new Vehicle();
        vehicle.setName(vehicleDTO.getName());
        vehicle.setModel(vehicleDTO.getModel());
        vehicle.setVehicleType(vehicleDTO.getVehicleType());
        vehicle.setRegistrationNumber(vehicleDTO.getRegistrationNumber());
        vehicle.setDailyRate(vehicleDTO.getDailyRate());
        vehicle.setStatus(Vehicle.VehicleStatus.AVAILABLE);
        vehicle.setFuelType(vehicleDTO.getFuelType());
        vehicle.setTransmission(vehicleDTO.getTransmission());
        vehicle.setCapacity(vehicleDTO.getCapacity());
        vehicle.setMileage(vehicleDTO.getMileage());
        vehicle.setImageUrl(vehicleDTO.getImageUrl());
        
        // Set owner if provided - validate that owner exists
        Long ownerId = vehicleDTO.getOwnerId();
        if (ownerId != null) {
            User owner = userRepository.findById(ownerId)
                .orElseThrow(() -> new IllegalArgumentException("Owner not found with ID: " + ownerId));
            vehicle.setOwner(owner);
        }
        
        vehicle.setCreatedAt(LocalDateTime.now());

        Vehicle savedVehicle = vehicleRepository.save(vehicle);
        return convertToDTO(savedVehicle);
    }

    @SuppressWarnings("null")
    public VehicleDTO updateVehicle(@NonNull Long id, VehicleDTO vehicleDTO) {
        Optional<Vehicle> vehicleOptional = vehicleRepository.findById(id);
        if (vehicleOptional.isEmpty()) {
            return null;
        }

        Vehicle vehicle = vehicleOptional.get();
        if (vehicleDTO.getName() != null) vehicle.setName(vehicleDTO.getName());
        if (vehicleDTO.getModel() != null) vehicle.setModel(vehicleDTO.getModel());
        if (vehicleDTO.getVehicleType() != null) vehicle.setVehicleType(vehicleDTO.getVehicleType());
        if (vehicleDTO.getDailyRate() != null) vehicle.setDailyRate(vehicleDTO.getDailyRate());
        if (vehicleDTO.getStatus() != null) vehicle.setStatus(Vehicle.VehicleStatus.valueOf(vehicleDTO.getStatus()));
        if (vehicleDTO.getFuelType() != null) vehicle.setFuelType(vehicleDTO.getFuelType());
        if (vehicleDTO.getTransmission() != null) vehicle.setTransmission(vehicleDTO.getTransmission());
        if (vehicleDTO.getCapacity() != null) vehicle.setCapacity(vehicleDTO.getCapacity());
        if (vehicleDTO.getMileage() != null) vehicle.setMileage(vehicleDTO.getMileage());
        if (vehicleDTO.getImageUrl() != null) vehicle.setImageUrl(vehicleDTO.getImageUrl());

        return convertToDTO(vehicleRepository.save(vehicle));
    }

    /**
     * Check if a vehicle can be deleted without actually deleting it.
     * Returns detailed information about blocking bookings.
     */
    public VehicleDeletionResponse checkDeletionEligibility(@NonNull Long id) {
        if (!vehicleRepository.existsById(id)) {
            return new VehicleDeletionResponse(false, "Vehicle not found");
        }

        // Get all types of bookings for this vehicle
        List<Booking> allNonCancelledBookings = bookingRepository.findNonCancelledBookingsByVehicleId(id);
        List<Booking> pendingBookings = bookingRepository.findPendingBookingsByVehicleId(id);
        List<Booking> confirmedBookings = bookingRepository.findConfirmedBookingsByVehicleId(id);
        List<Booking> cancelledBookings = bookingRepository.findCancelledBookingsByVehicleId(id);

        int pendingCount = pendingBookings.size();
        int confirmedCount = (int) confirmedBookings.stream()
            .filter(b -> b.getStatus() == Booking.BookingStatus.CONFIRMED)
            .count();
        int activeCount = (int) confirmedBookings.stream()
            .filter(b -> b.getStatus() == Booking.BookingStatus.ACTIVE)
            .count();
        int completedCount = (int) allNonCancelledBookings.stream()
            .filter(b -> b.getStatus() == Booking.BookingStatus.COMPLETED)
            .count();
        int cancelledCount = cancelledBookings.size();

        VehicleDeletionResponse response = new VehicleDeletionResponse();
        response.setPendingBookings(pendingCount);
        response.setConfirmedBookings(confirmedCount);
        response.setActiveRentals(activeCount);
        response.setCompletedBookings(completedCount);
        response.setCancelledBookings(cancelledCount);

        // Build booking details for display
        List<Map<String, Object>> bookingDetails = new ArrayList<>();
        
        if (!pendingBookings.isEmpty()) {
            for (Booking b : pendingBookings) {
                Map<String, Object> detail = new HashMap<>();
                detail.put("id", b.getId());
                detail.put("status", b.getStatus().toString());
                detail.put("startDate", b.getStartDate().toString());
                detail.put("endDate", b.getEndDate().toString());
                detail.put("customer", b.getUser() != null ? b.getUser().getEmail() : "Unknown");
                bookingDetails.add(detail);
            }
        }
        
        if (!confirmedBookings.isEmpty()) {
            for (Booking b : confirmedBookings) {
                Map<String, Object> detail = new HashMap<>();
                detail.put("id", b.getId());
                detail.put("status", b.getStatus().toString());
                detail.put("startDate", b.getStartDate().toString());
                detail.put("endDate", b.getEndDate().toString());
                detail.put("customer", b.getUser() != null ? b.getUser().getEmail() : "Unknown");
                bookingDetails.add(detail);
            }
        }
        
        response.setBookingDetails(bookingDetails);

        // Determine if deletion is allowed
        if (activeCount > 0) {
            response.setCanDelete(false);
            response.setMessage("Cannot delete vehicle with " + activeCount + " active rental(s). Please wait for the rental to complete or contact the customer.");
        } else if (confirmedCount > 0) {
            response.setCanDelete(false);
            response.setMessage("Cannot delete vehicle with " + confirmedCount + " confirmed booking(s). Please cancel these bookings first or wait for them to complete.");
        } else if (pendingCount > 0) {
            response.setCanDelete(false);
            response.setMessage("Cannot delete vehicle with " + pendingCount + " pending booking request(s). Please approve or decline these requests first.");
        } else if (!allNonCancelledBookings.isEmpty()) {
            // Only completed bookings remain - allow deletion
            response.setCanDelete(true);
            response.setMessage("Vehicle can be safely deleted. All previous bookings are completed.");
        } else {
            // No bookings at all
            response.setCanDelete(true);
            response.setMessage("Vehicle can be safely deleted. No bookings found.");
        }

        return response;
    }

    /**
     * Delete a vehicle with comprehensive booking checks.
     * Returns true if deletion was successful.
     * Throws IllegalStateException with detailed message if deletion is not possible.
     */
    public boolean deleteVehicle(@NonNull Long id) {
        if (!vehicleRepository.existsById(id)) {
            return false;
        }

        // Get comprehensive booking information
        VehicleDeletionResponse eligibility = checkDeletionEligibility(id);
        
        if (!eligibility.isCanDelete()) {
            throw new IllegalStateException(eligibility.getMessage());
        }

        vehicleRepository.deleteById(id);
        return true;
    }

    // Update only the vehicle status
    public VehicleDTO updateVehicleStatus(@NonNull Long id, String status) {
        Optional<Vehicle> vehicleOptional = vehicleRepository.findById(id);
        if (vehicleOptional.isEmpty()) {
            return null;
        }

        Vehicle vehicle = vehicleOptional.get();
        vehicle.setStatus(Vehicle.VehicleStatus.valueOf(status));
        return convertToDTO(vehicleRepository.save(vehicle));
    }

    private VehicleDTO convertToDTO(@NonNull Vehicle vehicle) {
        Long ownerId = null;
        if (vehicle.getOwner() != null) {
            ownerId = vehicle.getOwner().getId();
        }
        return new VehicleDTO(
                vehicle.getId(),
                vehicle.getName(),
                vehicle.getModel(),
                vehicle.getVehicleType(),
                vehicle.getRegistrationNumber(),
                vehicle.getDailyRate(),
                vehicle.getStatus().toString(),
                vehicle.getFuelType(),
                vehicle.getTransmission(),
                vehicle.getCapacity(),
                vehicle.getMileage(),
                vehicle.getImageUrl(),
                ownerId
        );
    }
}
