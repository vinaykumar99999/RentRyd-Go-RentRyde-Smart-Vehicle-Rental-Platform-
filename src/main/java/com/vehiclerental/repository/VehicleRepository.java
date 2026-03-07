package com.vehiclerental.repository;

import com.vehiclerental.model.Vehicle;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.time.LocalDate;
import java.util.List;

@Repository
public interface VehicleRepository extends JpaRepository<Vehicle, Long> {
    List<Vehicle> findByStatus(Vehicle.VehicleStatus status);
    
    List<Vehicle> findByVehicleType(String vehicleType);
    
    // Find vehicles by owner ID
    List<Vehicle> findByOwnerId(Long ownerId);
    
    @Query("SELECT v FROM Vehicle v WHERE v.status = 'AVAILABLE' AND v.id NOT IN " +
           "(SELECT b.vehicle.id FROM Booking b WHERE b.status NOT IN ('CANCELLED', 'COMPLETED') " +
           "AND ((b.startDate <= :endDate AND b.endDate >= :startDate)))")
    List<Vehicle> findAvailableVehicles(@Param("startDate") LocalDate startDate, 
                                       @Param("endDate") LocalDate endDate);
}
