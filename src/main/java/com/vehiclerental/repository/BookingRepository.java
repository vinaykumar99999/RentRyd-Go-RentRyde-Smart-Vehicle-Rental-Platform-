package com.vehiclerental.repository;

import com.vehiclerental.model.Booking;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface BookingRepository extends JpaRepository<Booking, Long> {
    List<Booking> findByUserId(Long userId);
    
    List<Booking> findByVehicleId(Long vehicleId);
    
    List<Booking> findByStatus(Booking.BookingStatus status);
    
    // Find all bookings for a vehicle (including pending, confirmed, active, completed - but not cancelled)
    @Query("SELECT b FROM Booking b WHERE b.vehicle.id = :vehicleId AND b.status != 'CANCELLED'")
    List<Booking> findNonCancelledBookingsByVehicleId(@Param("vehicleId") Long vehicleId);
    
    // Find all cancelled bookings for a vehicle
    @Query("SELECT b FROM Booking b WHERE b.vehicle.id = :vehicleId AND b.status = 'CANCELLED'")
    List<Booking> findCancelledBookingsByVehicleId(@Param("vehicleId") Long vehicleId);
    
    // Find active bookings for a vehicle (not cancelled or completed)
    @Query("SELECT b FROM Booking b WHERE b.vehicle.id = :vehicleId AND b.status NOT IN ('CANCELLED', 'COMPLETED')")
    List<Booking> findActiveBookingsByVehicleId(@Param("vehicleId") Long vehicleId);
    
    // Find pending booking requests for a vehicle
    @Query("SELECT b FROM Booking b WHERE b.vehicle.id = :vehicleId AND b.status = 'PENDING'")
    List<Booking> findPendingBookingsByVehicleId(@Param("vehicleId") Long vehicleId);
    
    // Find confirmed bookings (current or future) for a vehicle
    @Query("SELECT b FROM Booking b WHERE b.vehicle.id = :vehicleId AND b.status IN ('CONFIRMED', 'ACTIVE')")
    List<Booking> findConfirmedBookingsByVehicleId(@Param("vehicleId") Long vehicleId);
    
    // Count all non-cancelled bookings for a vehicle
    @Query("SELECT COUNT(b) FROM Booking b WHERE b.vehicle.id = :vehicleId AND b.status != 'CANCELLED'")
    long countNonCancelledBookingsByVehicleId(@Param("vehicleId") Long vehicleId);
    
    // Check for overlapping bookings - returns bookings that overlap with the given date range
    @Query("SELECT b FROM Booking b WHERE b.vehicle.id = :vehicleId AND b.status NOT IN ('CANCELLED', 'COMPLETED') AND " +
           "((b.startDate <= :endDate AND b.endDate >= :startDate))")
    List<Booking> findOverlappingBookings(@Param("vehicleId") Long vehicleId, 
                                          @Param("startDate") LocalDate startDate, 
                                          @Param("endDate") LocalDate endDate);
    
    // ===== Ownership-based access control methods =====
    
    // Find all bookings for vehicles owned by a specific admin
    @Query("SELECT b FROM Booking b JOIN b.vehicle v WHERE v.owner.id = :adminId")
    List<Booking> findByVehicleOwnerId(@Param("adminId") Long adminId);
    
    // Find pending bookings for vehicles owned by a specific admin
    @Query("SELECT b FROM Booking b JOIN b.vehicle v WHERE v.owner.id = :adminId AND b.status = 'PENDING'")
    List<Booking> findPendingBookingsByVehicleOwnerId(@Param("adminId") Long adminId);
    
    // Find booking by ID and verify ownership
    @Query("SELECT b FROM Booking b JOIN b.vehicle v WHERE b.id = :bookingId AND v.owner.id = :adminId")
    Optional<Booking> findByIdAndVehicleOwnerId(@Param("bookingId") Long bookingId, @Param("adminId") Long adminId);
    
    // Find bookings by status for vehicles owned by a specific admin
    @Query("SELECT b FROM Booking b JOIN b.vehicle v WHERE v.owner.id = :adminId AND b.status = :status")
    List<Booking> findByStatusAndVehicleOwnerId(@Param("adminId") Long adminId, @Param("status") Booking.BookingStatus status);
}
