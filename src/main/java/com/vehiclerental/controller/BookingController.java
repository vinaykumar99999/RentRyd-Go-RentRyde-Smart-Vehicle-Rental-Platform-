package com.vehiclerental.controller;

import com.vehiclerental.dto.ApiResponse;
import com.vehiclerental.dto.BookingDTO;
import com.vehiclerental.model.User;
import com.vehiclerental.repository.UserRepository;
import com.vehiclerental.service.BookingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.lang.NonNull;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

@RestController
@RequestMapping("/bookings")
public class BookingController {
    @Autowired
    private BookingService bookingService;

    @Autowired
    private UserRepository userRepository;

    @PostMapping
    public ResponseEntity<ApiResponse<BookingDTO>> createBooking(@RequestBody BookingDTO bookingDTO) {
        try {
            BookingDTO newBooking = bookingService.createBooking(bookingDTO);
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(ApiResponse.success("Booking created successfully", newBooking));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error("Invalid booking data", e.getMessage()));
        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(ApiResponse.error("Booking unavailable", e.getMessage()));
        }
    }

    @GetMapping("/my")
    public ResponseEntity<ApiResponse<List<BookingDTO>>> getMyBookings(@AuthenticationPrincipal User user) {
        try {
            // Get bookings for the logged-in customer
            List<BookingDTO> bookings = bookingService.getBookingsByUserId(user.getId());
            return ResponseEntity.ok(ApiResponse.success("My bookings retrieved", bookings));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("Error", e.getMessage()));
        }
    }
    
    @GetMapping("/all")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<ApiResponse<List<BookingDTO>>> getAllBookingsSuperAdmin() {
        try {
            // Super Admin sees ALL bookings
            List<BookingDTO> bookings = bookingService.getAllBookings();
            return ResponseEntity.ok(ApiResponse.success("All bookings retrieved", bookings));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("Error", e.getMessage()));
        }
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<BookingDTO>>> getMyBookings() {
        try {
            // Get current user from security context
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            String email = authentication.getName();
            
            // Find user by email from database
            User user = userRepository.findByEmail(email)
                    .orElse(null);
            
            // If user not found, return empty list
            if (user == null) {
                return ResponseEntity.ok(ApiResponse.success("Bookings retrieved", List.of()));
            }
            
            List<BookingDTO> bookings = bookingService.getBookingsByUserId(Objects.requireNonNull(user.getId()));
            return ResponseEntity.ok(ApiResponse.success("Bookings retrieved", bookings));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(ApiResponse.error("Unauthorized", e.getMessage()));
        }
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<ApiResponse<List<BookingDTO>>> getBookingsByUserId(@PathVariable @NonNull Long userId) {
        List<BookingDTO> bookings = bookingService.getBookingsByUserId(userId);
        return ResponseEntity.ok(ApiResponse.success("User bookings retrieved", bookings));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<BookingDTO>> getBookingById(@PathVariable @NonNull Long id) {
        Optional<BookingDTO> booking = bookingService.getBookingById(id);
        if (booking.isPresent()) {
            return ResponseEntity.ok(ApiResponse.success("Booking retrieved successfully", booking.get()));
        }
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(ApiResponse.error("Booking not found", "Booking with id " + id + " not found"));
    }

    @PutMapping("/{id}/status")
    @PreAuthorize("hasAnyRole('ADMIN', 'ADMIN_VEHICLE_OWNER')")
    public ResponseEntity<ApiResponse<BookingDTO>> updateBookingStatus(
            @PathVariable @NonNull Long id,
            @RequestParam String status,
            @AuthenticationPrincipal User user) {
        try {
            // Check if user is Super Admin - they cannot modify bookings
            if (user.getRole() == User.UserRole.SUPER_ADMIN) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body(ApiResponse.error("Access Denied", "Super Admin cannot modify booking status"));
            }
            // Validate ownership
            bookingService.validateOwnership(id, user.getId());
            BookingDTO updatedBooking = bookingService.updateBookingStatus(id, status);
            if (updatedBooking != null) {
                return ResponseEntity.ok(ApiResponse.success("Booking status updated", updatedBooking));
            }
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(ApiResponse.error("Booking not found", "Booking with id " + id + " not found"));
        } catch (BookingService.AccessDeniedException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(ApiResponse.error("Access Denied", e.getMessage()));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error("Invalid request", e.getMessage()));
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<String>> cancelBooking(@PathVariable @NonNull Long id) {
        if (bookingService.cancelBooking(id)) {
            return ResponseEntity.ok(ApiResponse.success("Booking cancelled successfully", "Booking with id " + id + " cancelled"));
        }
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(ApiResponse.error("Booking not found", "Booking with id " + id + " not found"));
    }

    // Admin endpoints for booking approval
    @GetMapping("/pending")
    @PreAuthorize("hasAnyRole('ADMIN', 'ADMIN_VEHICLE_OWNER', 'SUPER_ADMIN')")
    public ResponseEntity<ApiResponse<List<BookingDTO>>> getPendingBookings(@AuthenticationPrincipal User user) {
        List<BookingDTO> bookings;
        
        // Check if user is Super Admin - return all pending bookings (view only)
        if (user.getRole() == User.UserRole.SUPER_ADMIN) {
            bookings = bookingService.getAllPendingBookings();
        } else {
            // Return only pending bookings for vehicles owned by the current admin
            bookings = bookingService.getPendingBookingsByOwnerId(user.getId());
        }
        return ResponseEntity.ok(ApiResponse.success("Pending bookings retrieved", bookings));
    }
    
    // Get all bookings for admin's vehicles
    @GetMapping("/admin/all")
    @PreAuthorize("hasAnyRole('ADMIN', 'ADMIN_VEHICLE_OWNER', 'SUPER_ADMIN')")
    public ResponseEntity<ApiResponse<List<BookingDTO>>> getAllAdminBookings(@AuthenticationPrincipal User user) {
        List<BookingDTO> bookings;
        
        // Check if user is Super Admin - return all bookings (view only)
        if (user.getRole() == User.UserRole.SUPER_ADMIN) {
            bookings = bookingService.getAllBookings();
        } else {
            // Return all bookings for vehicles owned by the current admin
            bookings = bookingService.getBookingsByOwnerId(user.getId());
        }
        return ResponseEntity.ok(ApiResponse.success("Admin bookings retrieved", bookings));
    }

    @PostMapping("/{id}/approve")
    @PreAuthorize("hasAnyRole('ADMIN', 'ADMIN_VEHICLE_OWNER')")
    public ResponseEntity<ApiResponse<BookingDTO>> approveBooking(
            @PathVariable @NonNull Long id,
            @AuthenticationPrincipal User user) {
        try {
            // Check if user is Super Admin - they cannot approve bookings
            if (user.getRole() == User.UserRole.SUPER_ADMIN) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body(ApiResponse.error("Access Denied", "Super Admin cannot approve bookings"));
            }
            // Validate ownership
            bookingService.validateOwnership(id, user.getId());
            BookingDTO approved = bookingService.approveBooking(id);
            if (approved != null) {
                return ResponseEntity.ok(ApiResponse.success("Booking approved successfully", approved));
            }
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(ApiResponse.error("Booking not found", "Booking with id " + id + " not found or cannot be approved"));
        } catch (BookingService.AccessDeniedException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(ApiResponse.error("Access Denied", e.getMessage()));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error("Invalid request", e.getMessage()));
        }
    }

    @PostMapping("/{id}/decline")
    @PreAuthorize("hasAnyRole('ADMIN', 'ADMIN_VEHICLE_OWNER')")
    public ResponseEntity<ApiResponse<BookingDTO>> declineBooking(
            @PathVariable @NonNull Long id,
            @AuthenticationPrincipal User user) {
        try {
            // Check if user is Super Admin - they cannot decline bookings
            if (user.getRole() == User.UserRole.SUPER_ADMIN) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body(ApiResponse.error("Access Denied", "Super Admin cannot decline bookings"));
            }
            // Validate ownership
            bookingService.validateOwnership(id, user.getId());
            BookingDTO declined = bookingService.declineBooking(id);
            if (declined != null) {
                return ResponseEntity.ok(ApiResponse.success("Booking declined successfully", declined));
            }
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(ApiResponse.error("Booking not found", "Booking with id " + id + " not found or cannot be declined"));
        } catch (BookingService.AccessDeniedException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(ApiResponse.error("Access Denied", e.getMessage()));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error("Invalid request", e.getMessage()));
        }
    }
}
