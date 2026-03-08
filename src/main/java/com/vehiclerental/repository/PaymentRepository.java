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
}
