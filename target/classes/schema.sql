-- Database creation statements removed for compatibility with in-memory databases
-- Create Database
-- CREATE DATABASE IF NOT EXISTS vehicle_rental_db;
-- USE vehicle_rental_db;

-- Users Table
CREATE TABLE IF NOT EXISTS users (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    email VARCHAR(100) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    first_name VARCHAR(50),
    last_name VARCHAR(50),
    phone VARCHAR(15),
    address VARCHAR(255),
    role ENUM('CUSTOMER', 'ADMIN', 'ADMIN_VEHICLE_OWNER', 'SUPER_ADMIN') DEFAULT 'CUSTOMER',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_email (email),
    INDEX idx_role (role)
);

-- Vehicles Table
CREATE TABLE IF NOT EXISTS vehicles (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(100) NOT NULL,
    model VARCHAR(50) NOT NULL,
    vehicle_type VARCHAR(50) NOT NULL,
    registration_number VARCHAR(20) UNIQUE,
    daily_rate DECIMAL(10, 2) NOT NULL,
    status ENUM('AVAILABLE', 'RENTED', 'MAINTENANCE') DEFAULT 'AVAILABLE',
    fuel_type VARCHAR(20),
    transmission VARCHAR(20),
    capacity INT,
    mileage INT DEFAULT 0,
    image_url VARCHAR(255),
    owner_id BIGINT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_status (status),
    INDEX idx_vehicle_type (vehicle_type),
    INDEX idx_owner_id (owner_id),
    FOREIGN KEY (owner_id) REFERENCES users(id) ON DELETE SET NULL
);

-- Bookings Table
CREATE TABLE IF NOT EXISTS bookings (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    vehicle_id BIGINT NOT NULL,
    start_date DATE NOT NULL,
    end_date DATE NOT NULL,
    pickup_location VARCHAR(255),
    dropoff_location VARCHAR(255),
    number_of_days INT,
    daily_rate DECIMAL(10, 2),
    subtotal DECIMAL(10, 2),
    tax_amount DECIMAL(10, 2),
    total_amount DECIMAL(10, 2),
    status ENUM('PENDING', 'CONFIRMED', 'ACTIVE', 'COMPLETED', 'CANCELLED') DEFAULT 'PENDING',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE SET NULL,
    FOREIGN KEY (vehicle_id) REFERENCES vehicles(id) ON DELETE SET NULL,
    INDEX idx_user_id (user_id),
    INDEX idx_vehicle_id (vehicle_id),
    INDEX idx_status (status),
    INDEX idx_dates (start_date, end_date)
);

-- Payments Table
CREATE TABLE IF NOT EXISTS payments (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    booking_id BIGINT NOT NULL UNIQUE,
    user_id BIGINT NOT NULL,
    amount DECIMAL(10, 2) NOT NULL,
    tax_amount DECIMAL(10, 2),
    payment_method VARCHAR(50),
    transaction_id VARCHAR(100),
    status ENUM('PENDING', 'COMPLETED', 'FAILED', 'REFUNDED') DEFAULT 'PENDING',
    payment_date TIMESTAMP,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (booking_id) REFERENCES bookings(id) ON DELETE SET NULL,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE SET NULL,
    INDEX idx_booking_id (booking_id),
    INDEX idx_user_id (user_id),
    INDEX idx_status (status)
);

-- Audit Log Table
CREATE TABLE IF NOT EXISTS audit_logs (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT,
    action VARCHAR(255) NOT NULL,
    entity_type VARCHAR(50),
    entity_id BIGINT,
    changes TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id),
    INDEX idx_user_id (user_id),
    INDEX idx_created_at (created_at)
);

-- Notifications Table
CREATE TABLE IF NOT EXISTS notifications (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    title VARCHAR(255) NOT NULL,
    message TEXT NOT NULL,
    type ENUM('VEHICLE_DELETED', 'VEHICLE_MAINTENANCE', 'BOOKING_CANCELLED', 'BOOKING_CONFIRMED', 'BOOKING_STATUS_CHANGED', 'REFUND_PROCESSED', 'ADMIN_REQUEST', 'ADMIN_REQUEST_APPROVED', 'ADMIN_REQUEST_DECLINED', 'SYSTEM') DEFAULT 'SYSTEM',
    is_read BOOLEAN DEFAULT FALSE,
    related_vehicle_id BIGINT,
    related_booking_id BIGINT,
    related_user_id BIGINT,
    refund_amount DECIMAL(10, 2),
    request_status ENUM('PENDING', 'APPROVED', 'DECLINED'),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    INDEX idx_user_id (user_id),
    INDEX idx_is_read (is_read),
    INDEX idx_type (type),
    INDEX idx_created_at (created_at)
);

-- Insert Sample Vehicles
INSERT INTO vehicles (name, model, vehicle_type, registration_number, daily_rate, status, fuel_type, transmission, capacity, mileage, image_url) VALUES
('Toyota Camry', '2023', 'Sedan', 'TC2023001', 50.00, 'AVAILABLE', 'Petrol', 'Automatic', 5, 15000, '/vehicles/toyota-camry.jpg'),
('Honda CR-V', '2023', 'SUV', 'HCR2023001', 75.00, 'AVAILABLE', 'Petrol', 'Automatic', 7, 12000, '/vehicles/honda-crv.jpg'),
('Maruti Swift', '2023', 'Hatchback', 'MS2023001', 35.00, 'AVAILABLE', 'Petrol', 'Manual', 5, 20000, '/vehicles/swift.jpg'),
('Hyundai Creta', '2023', 'SUV', 'HC2023001', 60.00, 'AVAILABLE', 'Diesel', 'Automatic', 5, 18000, '/vehicles/creta.jpg'),
('Mahindra XUV500', '2022', 'SUV', 'MXU2022001', 85.00, 'AVAILABLE', 'Diesel', 'Automatic', 7, 25000, '/vehicles/xuv500.jpg'),
('Tata Tiago', '2023', 'Hatchback', 'TT2023001', 30.00, 'AVAILABLE', 'Petrol', 'Manual', 5, 10000, '/vehicles/tiago.jpg');
