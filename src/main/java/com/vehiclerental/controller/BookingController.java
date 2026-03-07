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
import org.springframework.security.core.Authentication;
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

    @GetMapping
    public ResponseEntity<ApiResponse<List<BookingDTO>>> getMyBookings() {
        try {
            // Get current user from security context
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            String email = authentication.getName();
            
            // Find user by email from database
            User user = userRepository.findByEmail(email)
                    .orElseThrow(() -> new IllegalStateException("User not found"));
            
            List<BookingDTO> bookings = bookingService.getBookingsByUserId(Objects.requireNonNull(user.getId()));
            return ResponseEntity.ok(ApiResponse.success("Bookings retrieved", bookings));
        } catch (IllegalStateException e) {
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
    public ResponseEntity<ApiResponse<BookingDTO>> updateBookingStatus(
            @PathVariable @NonNull Long id,
            @RequestParam String status) {
        BookingDTO updatedBooking = bookingService.updateBookingStatus(id, status);
        if (updatedBooking != null) {
            return ResponseEntity.ok(ApiResponse.success("Booking status updated", updatedBooking));
        }
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(ApiResponse.error("Booking not found", "Booking with id " + id + " not found"));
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
    public ResponseEntity<ApiResponse<List<BookingDTO>>> getPendingBookings() {
        List<BookingDTO> bookings = bookingService.getPendingBookings();
        return ResponseEntity.ok(ApiResponse.success("Pending bookings retrieved", bookings));
    }

    @PostMapping("/{id}/approve")
    public ResponseEntity<ApiResponse<BookingDTO>> approveBooking(@PathVariable @NonNull Long id) {
        BookingDTO approved = bookingService.approveBooking(id);
        if (approved != null) {
            return ResponseEntity.ok(ApiResponse.success("Booking approved successfully", approved));
        }
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(ApiResponse.error("Booking not found", "Booking with id " + id + " not found or cannot be approved"));
    }

    @PostMapping("/{id}/decline")
    public ResponseEntity<ApiResponse<BookingDTO>> declineBooking(@PathVariable @NonNull Long id) {
        BookingDTO declined = bookingService.declineBooking(id);
        if (declined != null) {
            return ResponseEntity.ok(ApiResponse.success("Booking declined successfully", declined));
        }
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(ApiResponse.error("Booking not found", "Booking with id " + id + " not found or cannot be declined"));
    }
}
