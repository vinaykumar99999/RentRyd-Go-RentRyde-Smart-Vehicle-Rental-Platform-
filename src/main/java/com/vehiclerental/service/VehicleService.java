package com.vehiclerental.service;

import com.vehiclerental.dto.VehicleDTO;
import com.vehiclerental.model.Vehicle;
import com.vehiclerental.model.User;
import com.vehiclerental.model.Booking;
import com.vehiclerental.repository.VehicleRepository;
import com.vehiclerental.repository.UserRepository;
import com.vehiclerental.repository.BookingRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.time.LocalDate;
import java.time.LocalDateTime;
import org.springframework.lang.NonNull;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class VehicleService {
    @Autowired
    private VehicleRepository vehicleRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private BookingRepository bookingRepository;

    public List<VehicleDTO> getAllVehicles() {
        return vehicleRepository.findAll().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public Optional<VehicleDTO> getVehicleById(@NonNull Long id) {
        return vehicleRepository.findById(id).map(this::convertToDTO);
    }

    public List<VehicleDTO> getAvailableVehicles(@NonNull LocalDate startDate, @NonNull LocalDate endDate) {
        return vehicleRepository.findAvailableVehicles(startDate, endDate).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public List<VehicleDTO> getVehiclesByType(@NonNull String vehicleType) {
        return vehicleRepository.findByVehicleType(vehicleType).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    // Get vehicles by owner (admin)
    public List<VehicleDTO> getVehiclesByOwner(Long ownerId) {
        return vehicleRepository.findByOwnerId(ownerId).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public VehicleDTO addVehicle(VehicleDTO vehicleDTO) {
        Vehicle vehicle = new Vehicle();
        vehicle.setName(vehicleDTO.getName());
        vehicle.setModel(vehicleDTO.getModel());
        vehicle.setVehicleType(vehicleDTO.getVehicleType());
        vehicle.setRegistrationNumber(vehicleDTO.getRegistrationNumber());
        vehicle.setDailyRate(vehicleDTO.getDailyRate());
        vehicle.setStatus(Vehicle.VehicleStatus.AVAILABLE);
        vehicle.setFuelType(vehicleDTO.getFuelType());
        vehicle.setTransmission(vehicleDTO.getTransmission());
        vehicle.setCapacity(vehicleDTO.getCapacity());
        vehicle.setMileage(vehicleDTO.getMileage());
        vehicle.setImageUrl(vehicleDTO.getImageUrl());
        
        // Set owner if provided - validate that owner exists
        Long ownerId = vehicleDTO.getOwnerId();
        if (ownerId != null) {
            User owner = userRepository.findById(ownerId)
                .orElseThrow(() -> new IllegalArgumentException("Owner not found with ID: " + ownerId));
            vehicle.setOwner(owner);
        }
        
        vehicle.setCreatedAt(LocalDateTime.now());

        Vehicle savedVehicle = vehicleRepository.save(vehicle);
        return convertToDTO(savedVehicle);
    }

    @SuppressWarnings("null")
    public VehicleDTO updateVehicle(@NonNull Long id, VehicleDTO vehicleDTO) {
        Optional<Vehicle> vehicleOptional = vehicleRepository.findById(id);
        if (vehicleOptional.isEmpty()) {
            return null;
        }

        Vehicle vehicle = vehicleOptional.get();
        if (vehicleDTO.getName() != null) vehicle.setName(vehicleDTO.getName());
        if (vehicleDTO.getModel() != null) vehicle.setModel(vehicleDTO.getModel());
        if (vehicleDTO.getVehicleType() != null) vehicle.setVehicleType(vehicleDTO.getVehicleType());
        if (vehicleDTO.getDailyRate() != null) vehicle.setDailyRate(vehicleDTO.getDailyRate());
        if (vehicleDTO.getStatus() != null) vehicle.setStatus(Vehicle.VehicleStatus.valueOf(vehicleDTO.getStatus()));
        if (vehicleDTO.getFuelType() != null) vehicle.setFuelType(vehicleDTO.getFuelType());
        if (vehicleDTO.getTransmission() != null) vehicle.setTransmission(vehicleDTO.getTransmission());
        if (vehicleDTO.getCapacity() != null) vehicle.setCapacity(vehicleDTO.getCapacity());
        if (vehicleDTO.getMileage() != null) vehicle.setMileage(vehicleDTO.getMileage());
        if (vehicleDTO.getImageUrl() != null) vehicle.setImageUrl(vehicleDTO.getImageUrl());

        return convertToDTO(vehicleRepository.save(vehicle));
    }

    public boolean deleteVehicle(@NonNull Long id) {
        if (vehicleRepository.existsById(id)) {
            // Check for active bookings before deleting
            List<Booking> activeBookings = bookingRepository.findActiveBookingsByVehicleId(id);
            if (!activeBookings.isEmpty()) {
                throw new IllegalStateException("Cannot delete vehicle with active bookings");
            }
            vehicleRepository.deleteById(id);
            return true;
        }
        return false;
    }

    private VehicleDTO convertToDTO(@NonNull Vehicle vehicle) {
        Long ownerId = null;
        if (vehicle.getOwner() != null) {
            ownerId = vehicle.getOwner().getId();
        }
        return new VehicleDTO(
                vehicle.getId(),
                vehicle.getName(),
                vehicle.getModel(),
                vehicle.getVehicleType(),
                vehicle.getRegistrationNumber(),
                vehicle.getDailyRate(),
                vehicle.getStatus().toString(),
                vehicle.getFuelType(),
                vehicle.getTransmission(),
                vehicle.getCapacity(),
                vehicle.getMileage(),
                vehicle.getImageUrl(),
                ownerId
        );
    }
}
