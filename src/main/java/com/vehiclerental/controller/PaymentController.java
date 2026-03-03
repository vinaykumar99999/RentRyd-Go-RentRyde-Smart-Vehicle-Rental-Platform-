package com.vehiclerental.controller;

import com.vehiclerental.dto.ApiResponse;
import com.vehiclerental.dto.PaymentDTO;
import com.vehiclerental.service.PaymentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.Optional;

@RestController
@RequestMapping("/payments")
public class PaymentController {
    @Autowired
    private PaymentService paymentService;

    @PostMapping("/process")
    public ResponseEntity<ApiResponse<PaymentDTO>> processPayment(
            @RequestParam Long bookingId,
            @RequestParam String paymentMethod) {
        PaymentDTO payment = paymentService.processPayment(bookingId, paymentMethod);
        if (payment != null) {
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(ApiResponse.success("Payment processed successfully", payment));
        }
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(ApiResponse.error("Payment processing failed", "Booking not found or payment already exists"));
    }

    @GetMapping("/booking/{bookingId}")
    public ResponseEntity<ApiResponse<PaymentDTO>> getPaymentByBookingId(@PathVariable Long bookingId) {
        Optional<PaymentDTO> payment = paymentService.getPaymentByBookingId(bookingId);
        if (payment.isPresent()) {
            return ResponseEntity.ok(ApiResponse.success("Payment retrieved successfully", payment.get()));
        }
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(ApiResponse.error("Payment not found", "Payment for booking " + bookingId + " not found"));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<PaymentDTO>> getPaymentById(@PathVariable Long id) {
        Optional<PaymentDTO> payment = paymentService.getPaymentById(id);
        if (payment.isPresent()) {
            return ResponseEntity.ok(ApiResponse.success("Payment retrieved successfully", payment.get()));
        }
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(ApiResponse.error("Payment not found", "Payment with id " + id + " not found"));
    }
}
