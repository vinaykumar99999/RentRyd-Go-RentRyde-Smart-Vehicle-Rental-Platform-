package com.vehiclerental.service;

import com.vehiclerental.dto.PaymentDTO;
import com.vehiclerental.model.Booking;
import com.vehiclerental.model.Notification;
import com.vehiclerental.model.Payment;
import com.vehiclerental.model.User;
import com.vehiclerental.repository.BookingRepository;
import com.vehiclerental.repository.PaymentRepository;
import com.vehiclerental.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;
import org.springframework.lang.NonNull;

@Service
public class PaymentService {
    @Autowired
    private PaymentRepository paymentRepository;

    @Autowired
    private BookingRepository bookingRepository;

    @Autowired
    private NotificationService notificationService;

    @Autowired
    private UserRepository userRepository;

    // Exception for access denied
    public static class AccessDeniedException extends RuntimeException {
        public AccessDeniedException(String message) {
            super(message);
        }
    }

    /**
     * Validate that the payment belongs to a vehicle owned by the given admin
     * @throws AccessDeniedException if payment doesn't belong to admin
     */
    public void validateOwnership(@NonNull Long paymentId, @NonNull Long adminId) {
        Payment payment = paymentRepository.findById(paymentId)
            .orElseThrow(() -> new IllegalArgumentException("Payment not found"));
        
        // If vehicle has no owner, allow access (for backwards compatibility with legacy data)
        // If vehicle has owner, check if it matches the admin
        if (payment.getBooking() != null && payment.getBooking().getVehicle() != null && 
            payment.getBooking().getVehicle().getOwner() != null && 
            !payment.getBooking().getVehicle().getOwner().getId().equals(adminId)) {
            throw new AccessDeniedException("Access denied: You do not own the vehicle for this payment");
        }
    }

    /**
     * Validate that the payment's booking belongs to a vehicle owned by the given admin
     * @throws AccessDeniedException if payment doesn't belong to admin
     */
    public void validateOwnershipByBookingId(@NonNull Long bookingId, @NonNull Long adminId) {
        Payment payment = paymentRepository.findByBookingId(bookingId)
            .orElseThrow(() -> new IllegalArgumentException("Payment not found"));
        
        // If vehicle has no owner, allow access (for backwards compatibility with legacy data)
        // If vehicle has owner, check if it matches the admin
        if (payment.getBooking() != null && payment.getBooking().getVehicle() != null && 
            payment.getBooking().getVehicle().getOwner() != null && 
            !payment.getBooking().getVehicle().getOwner().getId().equals(adminId)) {
            throw new AccessDeniedException("Access denied: You do not own the vehicle for this payment");
        }
    }

    /**
     * Check if payment belongs to a vehicle owned by admin
     * @return true if payment belongs to admin's vehicle, false otherwise
     */
    public boolean isPaymentOwner(@NonNull Long paymentId, @NonNull Long adminId) {
        Optional<Payment> paymentOpt = paymentRepository.findById(paymentId);
        if (paymentOpt.isEmpty()) {
            return false;
        }
        Payment payment = paymentOpt.get();
        // If vehicle has no owner, return true (for backwards compatibility)
        if (payment.getBooking() == null || payment.getBooking().getVehicle() == null || 
            payment.getBooking().getVehicle().getOwner() == null) {
            return true;
        }
        return payment.getBooking().getVehicle().getOwner().getId().equals(adminId);
    }


    public PaymentDTO processPayment(@NonNull Long bookingId, String paymentMethod) {
        Optional<Booking> bookingOptional = bookingRepository.findById(bookingId);
        if (bookingOptional.isEmpty()) {
            throw new IllegalStateException("Booking not found");
        }

        Booking booking = bookingOptional.get();
        
        // Check if booking is confirmed by admin
        if (booking.getStatus() != Booking.BookingStatus.CONFIRMED) {
            throw new IllegalStateException("Booking must be approved by admin before payment");
        }
        
        Optional<Payment> existingPayment = paymentRepository.findByBookingId(bookingId);

        if (existingPayment.isPresent()) {
            throw new IllegalStateException("Payment already exists for this booking");
        }

        Payment payment = new Payment();
        payment.setBooking(booking);
        payment.setUser(booking.getUser());
        payment.setAmount(booking.getTotalAmount());
        payment.setTaxAmount(booking.getTaxAmount());
        payment.setPaymentMethod(paymentMethod);
        payment.setTransactionId("TXN_" + UUID.randomUUID().toString());
        payment.setStatus(Payment.PaymentStatus.COMPLETED);
        payment.setPaymentDate(LocalDateTime.now());
        payment.setCreatedAt(LocalDateTime.now());

        Payment savedPayment = paymentRepository.save(payment);

        // Update booking status to ACTIVE after payment
        booking.setStatus(Booking.BookingStatus.ACTIVE);
        bookingRepository.save(booking);

        // Send payment confirmation notification to customer
        try {
            String notificationTitle = "Payment Successful";
            String notificationMessage = String.format(
                "Your payment of ₹%.2f has been processed successfully! Transaction ID: %s. Your booking (ID: %d) is now active.",
                savedPayment.getAmount(),
                savedPayment.getTransactionId(),
                bookingId
            );
            
            notificationService.createNotificationWithDetails(
                booking.getUser().getId(),
                notificationTitle,
                notificationMessage,
                Notification.NotificationType.BOOKING_CONFIRMED,
                booking.getVehicle() != null ? booking.getVehicle().getId() : null,
                bookingId,
                null
            );
            
            // Notify admins about successful payment
            List<User> admins = userRepository.findByRole(User.UserRole.ADMIN);
            admins.addAll(userRepository.findByRole(User.UserRole.SUPER_ADMIN));
            
            for (User admin : admins) {
                String adminMessage = String.format(
                    "Payment received: ₹%.2f from %s for booking ID: %d (%s)",
                    savedPayment.getAmount(),
                    booking.getUser().getEmail(),
                    bookingId,
                    booking.getVehicle() != null ? booking.getVehicle().getName() : "Vehicle"
                );
                notificationService.createNotification(
                    admin.getId(),
                    "Payment Received",
                    adminMessage,
                    Notification.NotificationType.BOOKING_CONFIRMED
                );
            }
        } catch (Exception e) {
            System.err.println("Failed to send payment notification: " + e.getMessage());
        }

        return convertToDTO(savedPayment);
    }

    public Optional<PaymentDTO> getPaymentByBookingId(@NonNull Long bookingId) {
        return paymentRepository.findByBookingId(bookingId).map(this::convertToDTO);
    }

    public Optional<PaymentDTO> getPaymentById(@NonNull Long id) {
        return paymentRepository.findById(id).map(this::convertToDTO);
    }
    
    /**
     * Get all payments for vehicles owned by a specific admin
     */
    public List<PaymentDTO> getPaymentsByOwnerId(@NonNull Long adminId) {
        return paymentRepository.findByVehicleOwnerId(adminId).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    /**
     * Get payment by booking ID for a specific admin
     */
    public Optional<PaymentDTO> getPaymentByBookingIdAndOwnerId(@NonNull Long bookingId, @NonNull Long adminId) {
        return paymentRepository.findByBookingIdAndVehicleOwnerId(bookingId, adminId)
                .map(this::convertToDTO);
    }

    private PaymentDTO convertToDTO(@NonNull Payment payment) {
        return new PaymentDTO(
                payment.getId(),
                payment.getBooking().getId(),
                payment.getUser().getId(),
                payment.getAmount(),
                payment.getTaxAmount(),
                payment.getPaymentMethod(),
                payment.getTransactionId(),
                payment.getStatus().toString(),
                payment.getPaymentDate()
        );
    }

    /**
     * Process a full refund for a booking
     * @param bookingId the booking to refund
     * @param reason the reason for the refund
     * @return the updated payment DTO with REFUNDED status
     */
    @SuppressWarnings("all")
    @org.springframework.transaction.annotation.Transactional
    public PaymentDTO processRefund(@NonNull Long bookingId, String reason) {
        Optional<Booking> bookingOptional = bookingRepository.findById(bookingId);
        if (bookingOptional.isEmpty()) {
            throw new IllegalArgumentException("Booking not found with id: " + bookingId);
        }

        Booking booking = bookingOptional.get();
        
        // Find the payment for this booking
        Optional<Payment> paymentOptional = paymentRepository.findByBookingId(bookingId);
        if (paymentOptional.isEmpty()) {
            throw new IllegalStateException("No payment found for booking: " + bookingId);
        }

        Payment payment = paymentOptional.get();
        
        // Check if already refunded
        if (payment.getStatus() == Payment.PaymentStatus.REFUNDED) {
            throw new IllegalStateException("Payment has already been refunded");
        }

        // Check if payment is completed
        if (payment.getStatus() != Payment.PaymentStatus.COMPLETED) {
            throw new IllegalStateException("Can only refund completed payments");
        }

        // Process the refund - in a real app, this would call a payment gateway API
        // For now, we'll just mark it as refunded
        payment.setStatus(Payment.PaymentStatus.REFUNDED);
        payment.setUpdatedAt(LocalDateTime.now());
        
        Payment savedPayment = paymentRepository.save(payment);

        // Send notification to the user about the refund
        try {
            String notificationTitle = "Refund Processed";
            String notificationMessage = String.format(
                "Your refund of ₹%.2f has been processed for your booking (ID: %d). %s",
                payment.getAmount(),
                bookingId,
                reason != null ? "Reason: " + reason : ""
            );
            
            notificationService.createNotificationWithDetails(
                payment.getUser().getId(),
                notificationTitle,
                notificationMessage,
                com.vehiclerental.model.Notification.NotificationType.REFUND_PROCESSED,
                booking.getVehicle() != null ? booking.getVehicle().getId() : null,
                bookingId,
                payment.getAmount()
            );
        } catch (Exception e) {
            // Log the error but don't fail the refund process
            System.err.println("Failed to send refund notification: " + e.getMessage());
        }

        return convertToDTO(savedPayment);
    }

    /**
     * Check if a booking has a completed payment that can be refunded
     */
    public boolean hasRefundablePayment(@NonNull Long bookingId) {
        Optional<Payment> paymentOptional = paymentRepository.findByBookingId(bookingId);
        return paymentOptional.isPresent() && 
               paymentOptional.get().getStatus() == Payment.PaymentStatus.COMPLETED;
    }

    /**
     * Get the refundable amount for a booking
     */
    public java.math.BigDecimal getRefundableAmount(@NonNull Long bookingId) {
        Optional<Payment> paymentOptional = paymentRepository.findByBookingId(bookingId);
        if (paymentOptional.isPresent() && paymentOptional.get().getStatus() == Payment.PaymentStatus.COMPLETED) {
            return paymentOptional.get().getAmount();
        }
        return java.math.BigDecimal.ZERO;
    }
}
