package com.vehiclerental.controller;

import com.vehiclerental.dto.ApiResponse;
import com.vehiclerental.dto.VehicleDTO;
import com.vehiclerental.dto.VehicleDeletionResponse;
import com.vehiclerental.model.User;
import com.vehiclerental.service.VehicleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.lang.NonNull;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/vehicles")
public class VehicleController {
    @Autowired
    private VehicleService vehicleService;

    @GetMapping
    public ResponseEntity<ApiResponse<List<VehicleDTO>>> getAllVehicles() {
        List<VehicleDTO> vehicles = vehicleService.getAllVehicles();
        return ResponseEntity.ok(ApiResponse.success("Vehicles retrieved successfully", vehicles));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<VehicleDTO>> getVehicleById(@PathVariable @NonNull Long id) {
        Optional<VehicleDTO> vehicle = vehicleService.getVehicleById(id);
        if (vehicle.isPresent()) {
            return ResponseEntity.ok(ApiResponse.success("Vehicle retrieved successfully", vehicle.get()));
        }
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(ApiResponse.error("Vehicle not found", "Vehicle with id " + id + " not found"));
    }

    @GetMapping("/available")
    public ResponseEntity<ApiResponse<List<VehicleDTO>>> getAvailableVehicles(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) @NonNull LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) @NonNull LocalDate endDate) {
        List<VehicleDTO> vehicles = vehicleService.getAvailableVehicles(startDate, endDate);
        return ResponseEntity.ok(ApiResponse.success("Available vehicles retrieved", vehicles));
    }

    @GetMapping("/type/{vehicleType}")
    public ResponseEntity<ApiResponse<List<VehicleDTO>>> getVehiclesByType(@PathVariable @NonNull String vehicleType) {
        List<VehicleDTO> vehicles = vehicleService.getVehiclesByType(vehicleType);
        return ResponseEntity.ok(ApiResponse.success("Vehicles retrieved by type", vehicles));
    }

    // Get current user's vehicles (for admin/vehicle owner)
    // Super Admin sees ALL vehicles
    @GetMapping("/my-vehicles")
    @PreAuthorize("hasAnyRole('ADMIN', 'ADMIN_VEHICLE_OWNER', 'SUPER_ADMIN')")
    public ResponseEntity<ApiResponse<List<VehicleDTO>>> getMyVehicles(@AuthenticationPrincipal User user) {
        if (user == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(ApiResponse.error("Unauthorized", "User not authenticated"));
        }
        
        // Check if Super Admin - return all vehicles
        boolean isSuperAdmin = user.getRole() == User.UserRole.SUPER_ADMIN;
        List<VehicleDTO> vehicles;
        if (isSuperAdmin) {
            vehicles = vehicleService.getAllVehicles();
        } else {
            vehicles = vehicleService.getVehiclesByOwner(user.getId());
        }
        return ResponseEntity.ok(ApiResponse.success("My vehicles retrieved successfully", vehicles));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'ADMIN_VEHICLE_OWNER')")
    public ResponseEntity<ApiResponse<VehicleDTO>> addVehicle(
            @RequestBody VehicleDTO vehicleDTO,
            @AuthenticationPrincipal User user) {
        // Set the owner from authenticated user
        if (vehicleDTO.getOwnerId() == null && user != null) {
            vehicleDTO.setOwnerId(user.getId());
        }
        VehicleDTO newVehicle = vehicleService.addVehicle(vehicleDTO);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Vehicle added successfully", newVehicle));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'ADMIN_VEHICLE_OWNER')")
    public ResponseEntity<ApiResponse<VehicleDTO>> updateVehicle(
            @PathVariable @NonNull Long id, 
            @RequestBody VehicleDTO vehicleDTO,
            @AuthenticationPrincipal User user) {
        try {
            // Validate ownership
            vehicleService.validateOwnership(id, user.getId());
            VehicleDTO updatedVehicle = vehicleService.updateVehicle(id, vehicleDTO);
            if (updatedVehicle != null) {
                return ResponseEntity.ok(ApiResponse.success("Vehicle updated successfully", updatedVehicle));
            }
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(ApiResponse.error("Vehicle not found", "Vehicle with id " + id + " not found"));
        } catch (VehicleService.AccessDeniedException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(ApiResponse.error("Access Denied", e.getMessage()));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error("Invalid request", e.getMessage()));
        }
    }

    // Update vehicle status only
    @PutMapping("/{id}/status")
    @PreAuthorize("hasAnyRole('ADMIN', 'ADMIN_VEHICLE_OWNER')")
    public ResponseEntity<ApiResponse<VehicleDTO>> updateVehicleStatus(
            @PathVariable @NonNull Long id, 
            @RequestParam @NonNull String status,
            @AuthenticationPrincipal User user) {
        try {
            // Validate ownership
            vehicleService.validateOwnership(id, user.getId());
            VehicleDTO updatedVehicle = vehicleService.updateVehicleStatus(id, status);
            if (updatedVehicle != null) {
                return ResponseEntity.ok(ApiResponse.success("Vehicle status updated successfully", updatedVehicle));
            }
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(ApiResponse.error("Vehicle not found", "Vehicle with id " + id + " not found"));
        } catch (VehicleService.AccessDeniedException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(ApiResponse.error("Access Denied", e.getMessage()));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error("Invalid request", e.getMessage()));
        }
    }

    // Check if vehicle can be deleted (admin only)
    @GetMapping("/{id}/deletion-eligibility")
    @PreAuthorize("hasAnyRole('ADMIN', 'ADMIN_VEHICLE_OWNER')")
    public ResponseEntity<ApiResponse<VehicleDeletionResponse>> checkDeletionEligibility(
            @PathVariable @NonNull Long id,
            @AuthenticationPrincipal User user) {
        try {
            // Validate ownership
            vehicleService.validateOwnership(id, user.getId());
            VehicleDeletionResponse response = vehicleService.checkDeletionEligibility(id);
            if (response.getMessage().equals("Vehicle not found")) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(ApiResponse.error("Vehicle not found", "Vehicle with id " + id + " not found"));
            }
            return ResponseEntity.ok(ApiResponse.success("Deletion eligibility checked", response));
        } catch (VehicleService.AccessDeniedException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(ApiResponse.error("Access Denied", e.getMessage()));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error("Invalid request", e.getMessage()));
        }
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'ADMIN_VEHICLE_OWNER')")
    public ResponseEntity<ApiResponse<String>> deleteVehicle(
            @PathVariable @NonNull Long id,
            @AuthenticationPrincipal User user) {
        try {
            // Validate ownership
            vehicleService.validateOwnership(id, user.getId());
            if (vehicleService.deleteVehicle(id)) {
                return ResponseEntity.ok(ApiResponse.success("Vehicle deleted successfully", "Vehicle with id " + id + " deleted"));
            }
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(ApiResponse.error("Vehicle not found", "Vehicle with id " + id + " not found"));
        } catch (VehicleService.AccessDeniedException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(ApiResponse.error("Access Denied", e.getMessage()));
        } catch (IllegalStateException e) {
            // Vehicle has active bookings
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(ApiResponse.error("Cannot delete vehicle", e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("Delete failed", e.getMessage()));
        }
    }

    /**
     * Force delete a vehicle even with active bookings.
     * This will cancel all pending/confirmed bookings and process refunds for paid bookings.
     * Customers will be notified about the cancellation and refunds.
     * NOTE: Super Admins cannot perform this action - only vehicle owners can.
     */
    @DeleteMapping("/{id}/force")
    @PreAuthorize("hasAnyRole('ADMIN', 'ADMIN_VEHICLE_OWNER')")
    public ResponseEntity<ApiResponse<Map<String, Object>>> forceDeleteVehicle(
            @PathVariable @NonNull Long id,
            @AuthenticationPrincipal User user) {
        try {
            // Validate ownership
            vehicleService.validateOwnership(id, user.getId());
            Map<String, Object> result = vehicleService.forceDeleteVehicle(id);
            if ((Boolean) result.get("success")) {
                String message = String.format("Vehicle deleted successfully. %d booking(s) cancelled, %d refund(s) processed.",
                    (Integer) result.get("cancelledBookings"),
                    (Integer) result.get("refundedBookings"));
                return ResponseEntity.ok(ApiResponse.success(message, result));
            }
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(ApiResponse.error("Vehicle not found", (String) result.get("message")));
        } catch (VehicleService.AccessDeniedException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(ApiResponse.error("Access Denied", e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("Force delete failed", e.getMessage()));
        }
    }
}
