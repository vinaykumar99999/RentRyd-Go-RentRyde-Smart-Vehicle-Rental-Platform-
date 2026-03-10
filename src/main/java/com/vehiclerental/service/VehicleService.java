package com.vehiclerental.service;

import com.vehiclerental.dto.VehicleDTO;
import com.vehiclerental.dto.VehicleDeletionResponse;
import com.vehiclerental.model.Vehicle;
import com.vehiclerental.model.User;
import com.vehiclerental.model.Booking;
import com.vehiclerental.model.Payment;
import com.vehiclerental.model.Notification;
import com.vehiclerental.repository.VehicleRepository;
import com.vehiclerental.repository.UserRepository;
import com.vehiclerental.repository.BookingRepository;
import com.vehiclerental.repository.PaymentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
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

    @Autowired
    private PaymentRepository paymentRepository;

    @Autowired
    private NotificationService notificationService;

    @Autowired
    private PaymentService paymentService;

    // Exception for access denied
    public static class AccessDeniedException extends RuntimeException {
        public AccessDeniedException(String message) {
            super(message);
        }
    }

    /**
     * Validate that the vehicle belongs to the given admin
     * @throws AccessDeniedException if vehicle doesn't belong to admin
     */
    public void validateOwnership(@NonNull Long vehicleId, @NonNull Long adminId) {
        Vehicle vehicle = vehicleRepository.findById(vehicleId)
            .orElseThrow(() -> new IllegalArgumentException("Vehicle not found"));
        
        // If vehicle has no owner, allow access (for backwards compatibility with legacy data)
        // If vehicle has owner, check if it matches the admin
        if (vehicle.getOwner() != null && !vehicle.getOwner().getId().equals(adminId)) {
            throw new AccessDeniedException("Access denied: You do not own this vehicle");
        }
    }

    /**
     * Check if vehicle belongs to admin
     * @return true if vehicle belongs to admin, false otherwise
     */
    public boolean isVehicleOwner(@NonNull Long vehicleId, @NonNull Long adminId) {
        Optional<Vehicle> vehicle = vehicleRepository.findById(vehicleId);
        if (vehicle.isEmpty()) {
            return false;
        }
        // If vehicle has no owner, return true (for backwards compatibility)
        if (vehicle.get().getOwner() == null) {
            return true;
        }
        return vehicle.get().getOwner().getId().equals(adminId);
    }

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
    @Transactional
    public boolean deleteVehicle(@NonNull Long id) {
        if (!vehicleRepository.existsById(id)) {
            return false;
        }

        // Get comprehensive booking information
        VehicleDeletionResponse eligibility = checkDeletionEligibility(id);
        
        if (!eligibility.isCanDelete()) {
            throw new IllegalStateException(eligibility.getMessage());
        }
        
        // Even when canDelete is true (all bookings completed), we need to
        // delete related payments first (FK constraint), then bookings, then vehicle
        List<Booking> allBookings = bookingRepository.findByVehicleId(id);
        
        // Delete payments for all bookings first (booking_id FK is NOT NULL in payments)
        if (!allBookings.isEmpty()) {
            List<Payment> payments = paymentRepository.findByBookingVehicleId(id);
            if (!payments.isEmpty()) {
                paymentRepository.deleteAll(payments);
            }
            // Now delete bookings
            bookingRepository.deleteAll(allBookings);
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
        String oldStatus = vehicle.getStatus().toString();
        vehicle.setStatus(Vehicle.VehicleStatus.valueOf(status));
        Vehicle savedVehicle = vehicleRepository.save(vehicle);
        
        // If status changed to MAINTENANCE, notify affected customers
        if ("MAINTENANCE".equals(status) && !status.equals(oldStatus)) {
            notifyAffectedCustomersForMaintenance(vehicle);
        }
        
        return convertToDTO(savedVehicle);
    }

    /**
     * Force delete a vehicle even with active bookings.
     * This will cancel all pending/confirmed bookings and process refunds for paid bookings.
     * @param id the vehicle ID to delete
     * @return Map containing deletion result and affected bookings info
     */
    @SuppressWarnings("all")
    @org.springframework.transaction.annotation.Transactional
    public Map<String, Object> forceDeleteVehicle(@NonNull Long id) {
        Map<String, Object> result = new HashMap<>();
        
        if (!vehicleRepository.existsById(id)) {
            result.put("success", false);
            result.put("message", "Vehicle not found");
            return result;
        }

        Optional<Vehicle> vehicleOpt = vehicleRepository.findById(id);
        if (vehicleOpt.isEmpty()) {
            result.put("success", false);
            result.put("message", "Vehicle not found");
            return result;
        }
        
        Vehicle vehicle = vehicleOpt.get();
        String vehicleName = vehicle.getName();
        
        // Get all non-cancelled bookings for this vehicle
        List<Booking> affectedBookings = bookingRepository.findNonCancelledBookingsByVehicleId(id);
        int cancelledCount = 0;
        int refundedCount = 0;
        
        for (Booking booking : affectedBookings) {
            try {
                // Cancel the booking
                booking.setStatus(Booking.BookingStatus.CANCELLED);
                booking.setUpdatedAt(LocalDateTime.now());
                bookingRepository.save(booking);
                cancelledCount++;
                
                // Check if there's a payment to refund
                if (paymentService.hasRefundablePayment(booking.getId())) {
                    try {
                        paymentService.processRefund(booking.getId(), 
                            "Vehicle " + vehicleName + " has been removed from the system");
                        refundedCount++;
                    } catch (Exception e) {
                        System.err.println("Failed to refund booking " + booking.getId() + ": " + e.getMessage());
                    }
                }
                
                // Send notification to customer about booking cancellation
                try {
                    String notificationMessage = String.format(
                        "Your booking (ID: %d) for vehicle '%s' (${%s} to ${%s}) has been cancelled because the vehicle has been removed from our fleet. ",
                        booking.getId(),
                        vehicleName,
                        booking.getStartDate(),
                        booking.getEndDate()
                    );
                    
                    if (paymentService.hasRefundablePayment(booking.getId())) {
                        notificationMessage += "A full refund has been processed to your account.";
                    } else {
                        notificationMessage += "Since no payment was made, no refund is required.";
                    }
                    
                    notificationService.createNotificationWithDetails(
                        booking.getUser().getId(),
                        "Booking Cancelled - Vehicle Removed",
                        notificationMessage,
                        Notification.NotificationType.VEHICLE_DELETED,
                        id,
                        booking.getId(),
                        paymentService.getRefundableAmount(booking.getId())
                    );
                } catch (Exception e) {
                    System.err.println("Failed to send notification for booking " + booking.getId() + ": " + e.getMessage());
                }
                
            } catch (Exception e) {
                System.err.println("Failed to cancel booking " + booking.getId() + ": " + e.getMessage());
            }
        }
        
        // Delete payments and bookings before deleting vehicle (foreign key constraint)
        try {
            // Get all bookings for this vehicle
            List<Booking> allBookings = bookingRepository.findByVehicleId(id);
            
            // Delete payments for all bookings first
            List<Payment> payments = paymentRepository.findByBookingVehicleId(id);
            if (!payments.isEmpty()) {
                paymentRepository.deleteAll(payments);
            }
            
            // Then delete all bookings
            if (!allBookings.isEmpty()) {
                bookingRepository.deleteAll(allBookings);
            }
        } catch (Exception e) {
            System.err.println("Failed to delete bookings/payments: " + e.getMessage());
        }
        
        // Delete the vehicle
        vehicleRepository.deleteById(id);
        
        result.put("success", true);
        result.put("message", "Vehicle deleted successfully");
        result.put("vehicleName", vehicleName);
        result.put("cancelledBookings", cancelledCount);
        result.put("refundedBookings", refundedCount);
        
        return result;
    }

    /**
     * Notify customers when vehicle status is changed to MAINTENANCE
     */
    @SuppressWarnings("all")
    private void notifyAffectedCustomersForMaintenance(Vehicle vehicle) {
        // Get all pending and confirmed bookings for this vehicle
        List<Booking> affectedBookings = bookingRepository.findNonCancelledBookingsByVehicleId(vehicle.getId());
        
        for (Booking booking : affectedBookings) {
            if (booking.getStatus() == Booking.BookingStatus.PENDING || 
                booking.getStatus() == Booking.BookingStatus.CONFIRMED) {
                
                try {
                    String notificationMessage = String.format(
                        "Your booking (ID: %d) for vehicle '%s' (scheduled from %s to %s) may be affected. " +
                        "The vehicle has been set to MAINTENANCE status. Please contact support for more information.",
                        booking.getId(),
                        vehicle.getName(),
                        booking.getStartDate(),
                        booking.getEndDate()
                    );
                    
                    notificationService.createNotificationWithDetails(
                        booking.getUser().getId(),
                        "Vehicle Maintenance Update",
                        notificationMessage,
                        Notification.NotificationType.VEHICLE_MAINTENANCE,
                        vehicle.getId(),
                        booking.getId(),
                        null
                    );
                } catch (Exception e) {
                    System.err.println("Failed to send maintenance notification: " + e.getMessage());
                }
            }
        }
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
