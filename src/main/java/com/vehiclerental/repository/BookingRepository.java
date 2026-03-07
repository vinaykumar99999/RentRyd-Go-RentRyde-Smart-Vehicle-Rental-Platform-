package com.vehiclerental.repository;

import com.vehiclerental.model.Booking;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.time.LocalDate;
import java.util.List;

@Repository
public interface BookingRepository extends JpaRepository<Booking, Long> {
    List<Booking> findByUserId(Long userId);
    
    List<Booking> findByVehicleId(Long vehicleId);
    
    List<Booking> findByStatus(Booking.BookingStatus status);
    
    // Find active bookings for a vehicle (not cancelled or completed)
    @Query("SELECT b FROM Booking b WHERE b.vehicle.id = :vehicleId AND b.status NOT IN ('CANCELLED', 'COMPLETED')")
    List<Booking> findActiveBookingsByVehicleId(@Param("vehicleId") Long vehicleId);
    
    // Check for overlapping bookings - returns bookings that overlap with the given date range
    @Query("SELECT b FROM Booking b WHERE b.vehicle.id = :vehicleId AND b.status NOT IN ('CANCELLED', 'COMPLETED') AND " +
           "((b.startDate <= :endDate AND b.endDate >= :startDate))")
    List<Booking> findOverlappingBookings(@Param("vehicleId") Long vehicleId, 
                                          @Param("startDate") LocalDate startDate, 
                                          @Param("endDate") LocalDate endDate);
}
