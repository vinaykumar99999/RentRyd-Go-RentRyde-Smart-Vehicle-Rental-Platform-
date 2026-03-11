package com.vehiclerental.controller;

import com.vehiclerental.dto.ApiResponse;
import com.vehiclerental.dto.BookingDTO;
import com.vehiclerental.dto.PaymentDTO;
import com.vehiclerental.model.User;
import com.vehiclerental.service.AdminService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.lang.NonNull;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/admin")
public class AdminController {
    @Autowired
    private AdminService adminService;

    @GetMapping("/stats")
    @PreAuthorize("hasAnyRole('ADMIN', 'ADMIN_VEHICLE_OWNER', 'SUPER_ADMIN')")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getDashboardStats(@AuthenticationPrincipal User user) {
        boolean isSuperAdmin = adminService.isSuperAdmin(user);
        Map<String, Object> stats = adminService.getDashboardStats(user.getId(), isSuperAdmin);
        return ResponseEntity.ok(ApiResponse.success("Dashboard statistics retrieved", stats));
    }

    @GetMapping("/bookings")
    @PreAuthorize("hasAnyRole('ADMIN', 'ADMIN_VEHICLE_OWNER', 'SUPER_ADMIN')")
    public ResponseEntity<ApiResponse<List<BookingDTO>>> getAllBookings(@AuthenticationPrincipal User user) {
        boolean isSuperAdmin = adminService.isSuperAdmin(user);
        List<BookingDTO> bookings = adminService.getAllBookings(user.getId(), isSuperAdmin);
        return ResponseEntity.ok(ApiResponse.success("All bookings retrieved", bookings));
    }

    @PutMapping("/bookings/{bookingId}/status")
    @PreAuthorize("hasAnyRole('ADMIN', 'ADMIN_VEHICLE_OWNER')")
    public ResponseEntity<ApiResponse<BookingDTO>> updateBookingStatus(
            @PathVariable @NonNull Long bookingId,
            @RequestParam String status,
            @AuthenticationPrincipal User user) {
        try {
            // Check if user is Super Admin - they cannot modify bookings
            if (user.getRole() == User.UserRole.SUPER_ADMIN) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body(ApiResponse.error("Access Denied", "Super Admin cannot modify bookings"));
            }
            BookingDTO updatedBooking = adminService.updateBookingStatus(bookingId, status, user.getId(), false);
            if (updatedBooking != null) {
                return ResponseEntity.ok(ApiResponse.success("Booking status updated", updatedBooking));
            }
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(ApiResponse.error("Booking not found", "Booking not found or you don't have permission to update it"));
        } catch (AdminService.AccessDeniedException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(ApiResponse.error("Access Denied", e.getMessage()));
        }
    }

    @GetMapping("/payments")
    @PreAuthorize("hasAnyRole('ADMIN', 'ADMIN_VEHICLE_OWNER', 'SUPER_ADMIN')")
    public ResponseEntity<ApiResponse<List<PaymentDTO>>> getAllPayments(@AuthenticationPrincipal User user) {
        boolean isSuperAdmin = adminService.isSuperAdmin(user);
        List<PaymentDTO> payments = adminService.getAllPayments(user.getId(), isSuperAdmin);
        return ResponseEntity.ok(ApiResponse.success("All payments retrieved", payments));
    }

    @GetMapping("/users/{userId}/bookings")
    public ResponseEntity<ApiResponse<List<BookingDTO>>> getUserBookingHistory(@PathVariable @NonNull Long userId) {
        List<BookingDTO> bookings = adminService.getUserBookingHistory(userId);
        return ResponseEntity.ok(ApiResponse.success("User booking history retrieved", bookings));
    }

    @GetMapping("/reports")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getReports() {
        Map<String, Object> reports = adminService.getReports();
        return ResponseEntity.ok(ApiResponse.success("Reports retrieved", reports));
    }

    // Super Admin endpoints for user management
    @GetMapping("/users")
    public ResponseEntity<ApiResponse<List<User>>> getAllUsers() {
        List<User> users = adminService.getAllUsers();
        return ResponseEntity.ok(ApiResponse.success("All users retrieved", users));
    }

    @GetMapping("/users/{userId}")
    public ResponseEntity<ApiResponse<User>> getUserById(@PathVariable @NonNull Long userId) {
        User user = adminService.getUserById(userId);
        if (user != null) {
            return ResponseEntity.ok(ApiResponse.success("User retrieved", user));
        }
        return ResponseEntity.notFound().build();
    }

    @PutMapping("/users/{userId}")
    public ResponseEntity<ApiResponse<User>> updateUser(
            @PathVariable @NonNull Long userId,
            @RequestBody Map<String, String> userData) {
        User updatedUser = adminService.updateUser(userId, userData);
        if (updatedUser != null) {
            return ResponseEntity.ok(ApiResponse.success("User updated successfully", updatedUser));
        }
        return ResponseEntity.badRequest().body(ApiResponse.error("Failed to update user", "User not found"));
    }

    @DeleteMapping("/users/{userId}")
    public ResponseEntity<ApiResponse<String>> deleteUser(@PathVariable @NonNull Long userId) {
        boolean deleted = adminService.deleteUser(userId);
        if (deleted) {
            return ResponseEntity.ok(ApiResponse.success("User deleted successfully", "User " + userId + " has been deleted"));
        }
        return ResponseEntity.badRequest().body(ApiResponse.error("Failed to delete user", "User not found or cannot delete super admin"));
    }

    @PutMapping("/users/{userId}/role")
    public ResponseEntity<ApiResponse<User>> updateUserRole(
            @PathVariable @NonNull Long userId,
            @RequestParam String role) {
        User updatedUser = adminService.updateUserRole(userId, role);
        if (updatedUser != null) {
            return ResponseEntity.ok(ApiResponse.success("User role updated successfully", updatedUser));
        }
        return ResponseEntity.badRequest().body(ApiResponse.error("Failed to update role", "User not found or invalid role"));
    }

    @PostMapping("/users/{userId}/promote")
    public ResponseEntity<ApiResponse<User>> promoteToAdmin(@PathVariable @NonNull Long userId) {
        User updatedUser = adminService.promoteToAdmin(userId);
        if (updatedUser != null) {
            return ResponseEntity.ok(ApiResponse.success("User promoted to admin successfully", updatedUser));
        }
        return ResponseEntity.badRequest().body(ApiResponse.error("Failed to promote user", "User not found"));
    }

    @PostMapping("/users/{userId}/demote")
    public ResponseEntity<ApiResponse<User>> demoteToCustomer(@PathVariable @NonNull Long userId) {
        User updatedUser = adminService.demoteToCustomer(userId);
        if (updatedUser != null) {
            return ResponseEntity.ok(ApiResponse.success("User demoted to customer successfully", updatedUser));
        }
        return ResponseEntity.badRequest().body(ApiResponse.error("Failed to demote user", "User not found or cannot demote super admin"));
    }
}
