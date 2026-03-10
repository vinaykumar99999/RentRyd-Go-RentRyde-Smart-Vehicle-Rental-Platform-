package com.vehiclerental.controller;

import com.vehiclerental.dto.ApiResponse;
import com.vehiclerental.dto.PaymentDTO;
import com.vehiclerental.model.User;
import com.vehiclerental.service.PaymentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.lang.NonNull;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/payments")
public class PaymentController {
    @Autowired
    private PaymentService paymentService;

    // Admin endpoint - get all payments for admin's vehicles
    @GetMapping("/admin/all")
    @PreAuthorize("hasAnyRole('ADMIN', 'ADMIN_VEHICLE_OWNER', 'SUPER_ADMIN')")
    public ResponseEntity<ApiResponse<List<PaymentDTO>>> getAllAdminPayments(@AuthenticationPrincipal User user) {
        List<PaymentDTO> payments = paymentService.getPaymentsByOwnerId(user.getId());
        return ResponseEntity.ok(ApiResponse.success("Admin payments retrieved", payments));
    }

    @PostMapping("/process")
    public ResponseEntity<ApiResponse<PaymentDTO>> processPayment(
            @RequestParam @NonNull Long bookingId,
            @RequestParam @NonNull String paymentMethod) {
        try {
            PaymentDTO payment = paymentService.processPayment(bookingId, paymentMethod);
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(ApiResponse.success("Payment processed successfully", payment));
        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error("Payment failed", e.getMessage()));
        }
    }

    @GetMapping("/booking/{bookingId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'ADMIN_VEHICLE_OWNER', 'SUPER_ADMIN')")
    public ResponseEntity<ApiResponse<PaymentDTO>> getPaymentByBookingId(
            @PathVariable @NonNull Long bookingId,
            @AuthenticationPrincipal User user) {
        try {
            // Validate ownership - admin can only view payments for their vehicles
            paymentService.validateOwnershipByBookingId(bookingId, user.getId());
            Optional<PaymentDTO> payment = paymentService.getPaymentByBookingId(bookingId);
            if (payment.isPresent()) {
                return ResponseEntity.ok(ApiResponse.success("Payment retrieved successfully", payment.get()));
            }
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(ApiResponse.error("Payment not found", "Payment for booking " + bookingId + " not found"));
        } catch (PaymentService.AccessDeniedException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(ApiResponse.error("Access Denied", e.getMessage()));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error("Invalid request", e.getMessage()));
        }
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'ADMIN_VEHICLE_OWNER', 'SUPER_ADMIN')")
    public ResponseEntity<ApiResponse<PaymentDTO>> getPaymentById(
            @PathVariable @NonNull Long id,
            @AuthenticationPrincipal User user) {
        try {
            // Validate ownership
            paymentService.validateOwnership(id, user.getId());
            Optional<PaymentDTO> payment = paymentService.getPaymentById(id);
            if (payment.isPresent()) {
                return ResponseEntity.ok(ApiResponse.success("Payment retrieved successfully", payment.get()));
            }
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(ApiResponse.error("Payment not found", "Payment with id " + id + " not found"));
        } catch (PaymentService.AccessDeniedException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(ApiResponse.error("Access Denied", e.getMessage()));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error("Invalid request", e.getMessage()));
        }
    }
}
