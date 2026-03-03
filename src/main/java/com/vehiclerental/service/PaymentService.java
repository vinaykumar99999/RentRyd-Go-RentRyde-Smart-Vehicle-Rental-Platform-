package com.vehiclerental.service;

import com.vehiclerental.dto.PaymentDTO;
import com.vehiclerental.model.Booking;
import com.vehiclerental.model.Payment;
import com.vehiclerental.repository.BookingRepository;
import com.vehiclerental.repository.PaymentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;
import org.springframework.lang.NonNull;

@Service
public class PaymentService {
    @Autowired
    private PaymentRepository paymentRepository;

    @Autowired
    private BookingRepository bookingRepository;


    public PaymentDTO processPayment(@NonNull Long bookingId, String paymentMethod) {
        Optional<Booking> bookingOptional = bookingRepository.findById(bookingId);
        if (bookingOptional.isEmpty()) {
            return null;
        }

        Booking booking = bookingOptional.get();
        Optional<Payment> existingPayment = paymentRepository.findByBookingId(bookingId);

        if (existingPayment.isPresent()) {
            return null; // Payment already exists for this booking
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

        // Update booking status to confirmed
        booking.setStatus(Booking.BookingStatus.CONFIRMED);
        bookingRepository.save(booking);

        return convertToDTO(savedPayment);
    }

    public Optional<PaymentDTO> getPaymentByBookingId(@NonNull Long bookingId) {
        return paymentRepository.findByBookingId(bookingId).map(this::convertToDTO);
    }

    public Optional<PaymentDTO> getPaymentById(@NonNull Long id) {
        return paymentRepository.findById(id).map(this::convertToDTO);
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
}
