package com.vehiclerental.config;

import com.vehiclerental.model.User;
import com.vehiclerental.model.Vehicle;
import com.vehiclerental.repository.UserRepository;
import com.vehiclerental.repository.VehicleRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import java.time.LocalDateTime;
import java.util.Optional;
import org.springframework.lang.NonNull;

@Component
public class DataInitializer implements CommandLineRunner {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private VehicleRepository vehicleRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) throws Exception {
        // Create default super admin user if not exists
        // To update admin credentials, either:
        // 1. Delete the existing user from database and restart, OR
        // 2. Use SQL: UPDATE users SET email='newemail', password='$2...' WHERE role='SUPER_ADMIN';
        // Note: Password must be BCrypt encoded
        Optional<User> superAdminUser = userRepository.findByEmail("superadmin@vehiclerental.com");
        if (superAdminUser.isEmpty()) {
            User superAdmin = new User();
            superAdmin.setEmail("superadmin@vehiclerental.com");
            superAdmin.setPassword(passwordEncoder.encode("superadmin123"));
            superAdmin.setFirstName("Super");
            superAdmin.setLastName("Admin");
            superAdmin.setPhone("9999999999");
            superAdmin.setAddress("Admin Headquarters");
            superAdmin.setRole(User.UserRole.SUPER_ADMIN);
            superAdmin.setCreatedAt(LocalDateTime.now());
            userRepository.save(superAdmin);
            System.out.println("[INIT] Super Admin created: superadmin@vehiclerental.com / superadmin123");
        }

        // Create default admin user if not exists
        Optional<User> adminUser = userRepository.findByEmail("admin@vehiclerental.com");
        if (adminUser.isEmpty()) {
            User admin = new User();
            admin.setEmail("admin@vehiclerental.com");
            admin.setPassword(passwordEncoder.encode("admin123"));
            admin.setFirstName("Admin");
            admin.setLastName("User");
            admin.setPhone("9999999999");
            admin.setAddress("Admin Office");
            admin.setRole(User.UserRole.ADMIN);
            admin.setCreatedAt(LocalDateTime.now());
            userRepository.save(admin);
            System.out.println("[INIT] Admin user created: admin@vehiclerental.com / admin123");
        }

        // Create default customer user if not exists
        Optional<User> customerUser = userRepository.findByEmail("customer@vehiclerental.com");
        if (customerUser.isEmpty()) {
            User customer = new User();
            customer.setEmail("customer@vehiclerental.com");
            customer.setPassword(passwordEncoder.encode("customer123"));
            customer.setFirstName("Test");
            customer.setLastName("Customer");
            customer.setPhone("9876543210");
            customer.setAddress("Customer Address");
            customer.setRole(User.UserRole.CUSTOMER);
            customer.setCreatedAt(LocalDateTime.now());
            userRepository.save(customer);
            System.out.println("[INIT] Customer user created: customer@vehiclerental.com / customer123");
        }

        // Create sample vehicles if none exist
        if (vehicleRepository.count() == 0) {
            createSampleVehicles();
            System.out.println("[INIT] Sample vehicles created");
        }
    }

    private void createSampleVehicles() {
        Vehicle[] vehicles = {
            createVehicle("Toyota Camry", "2023", "Sedan", "TC2023001", new java.math.BigDecimal("50.00"), "AVAILABLE", "Petrol", "Automatic", 5, 15000),
            createVehicle("Honda CR-V", "2023", "SUV", "HCR2023001", new java.math.BigDecimal("75.00"), "AVAILABLE", "Petrol", "Automatic", 7, 12000),
            createVehicle("Maruti Swift", "2023", "Hatchback", "MS2023001", new java.math.BigDecimal("35.00"), "AVAILABLE", "Petrol", "Manual", 5, 20000),
            createVehicle("Hyundai Creta", "2023", "SUV", "HC2023001", new java.math.BigDecimal("60.00"), "AVAILABLE", "Diesel", "Automatic", 5, 18000),
            createVehicle("Mahindra XUV500", "2022", "SUV", "MXU2022001", new java.math.BigDecimal("85.00"), "AVAILABLE", "Diesel", "Automatic", 7, 25000),
            createVehicle("Tata Tiago", "2023", "Hatchback", "TT2023001", new java.math.BigDecimal("30.00"), "AVAILABLE", "Petrol", "Manual", 5, 10000)
        };

        for (Vehicle vehicle : vehicles) {
            if (vehicle != null) {
                vehicleRepository.save(vehicle);
            }
        }
    }

    private @NonNull Vehicle createVehicle(String name, String model, String type, String regNum, java.math.BigDecimal dailyRate, String status, String fuelType, String transmission, Integer capacity, Integer mileage) {
        Vehicle vehicle = new Vehicle();
        vehicle.setName(name);
        vehicle.setModel(model);
        vehicle.setVehicleType(type);
        vehicle.setRegistrationNumber(regNum);
        vehicle.setDailyRate(dailyRate);
        vehicle.setStatus(Vehicle.VehicleStatus.AVAILABLE);
        vehicle.setFuelType(fuelType);
        vehicle.setTransmission(transmission);
        vehicle.setCapacity(capacity);
        vehicle.setMileage(mileage);
        vehicle.setImageUrl("/vehicles/" + name.toLowerCase().replace(" ", "-") + ".jpg");
        vehicle.setCreatedAt(LocalDateTime.now());
        return vehicle;
    }
}
