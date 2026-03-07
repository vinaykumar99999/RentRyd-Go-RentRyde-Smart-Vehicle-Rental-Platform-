package com.vehiclerental.controller;

import com.vehiclerental.dto.ApiResponse;
import com.vehiclerental.dto.PaymentDTO;
import com.vehiclerental.service.PaymentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.lang.NonNull;
import org.springframework.web.bind.annotation.*;
import java.util.Optional;

@RestController
@RequestMapping("/payments")
public class PaymentController {
    @Autowired
    private PaymentService paymentService;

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
    public ResponseEntity<ApiResponse<PaymentDTO>> getPaymentByBookingId(@PathVariable @NonNull Long bookingId) {
        Optional<PaymentDTO> payment = paymentService.getPaymentByBookingId(bookingId);
        if (payment.isPresent()) {
            return ResponseEntity.ok(ApiResponse.success("Payment retrieved successfully", payment.get()));
        }
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(ApiResponse.error("Payment not found", "Payment for booking " + bookingId + " not found"));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<PaymentDTO>> getPaymentById(@PathVariable @NonNull Long id) {
        Optional<PaymentDTO> payment = paymentService.getPaymentById(id);
        if (payment.isPresent()) {
            return ResponseEntity.ok(ApiResponse.success("Payment retrieved successfully", payment.get()));
        }
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(ApiResponse.error("Payment not found", "Payment with id " + id + " not found"));
    }
}
