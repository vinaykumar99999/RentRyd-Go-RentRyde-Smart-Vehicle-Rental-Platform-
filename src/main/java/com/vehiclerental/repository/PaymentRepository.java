package com.vehiclerental.repository;

import com.vehiclerental.model.Payment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface PaymentRepository extends JpaRepository<Payment, Long> {
    Optional<Payment> findByBookingId(Long bookingId);
    
    // Find all payments for bookings associated with a vehicle
    @Query("SELECT p FROM Payment p WHERE p.booking.vehicle.id = :vehicleId")
    List<Payment> findByBookingVehicleId(@Param("vehicleId") Long vehicleId);
    
    // ===== Ownership-based access control methods =====
    
    // Find all payments for vehicles owned by a specific admin
    @Query("SELECT p FROM Payment p JOIN p.booking b JOIN b.vehicle v WHERE v.owner.id = :adminId")
    List<Payment> findByVehicleOwnerId(@Param("adminId") Long adminId);
    
    // Find payment by ID and verify ownership through booking->vehicle->owner
    @Query("SELECT p FROM Payment p JOIN p.booking b JOIN b.vehicle v WHERE p.id = :paymentId AND v.owner.id = :adminId")
    Optional<Payment> findByIdAndVehicleOwnerId(@Param("paymentId") Long paymentId, @Param("adminId") Long adminId);
    
    // Find payment by booking ID and verify ownership
    @Query("SELECT p FROM Payment p JOIN p.booking b JOIN b.vehicle v WHERE b.id = :bookingId AND v.owner.id = :adminId")
    Optional<Payment> findByBookingIdAndVehicleOwnerId(@Param("bookingId") Long bookingId, @Param("adminId") Long adminId);
}
