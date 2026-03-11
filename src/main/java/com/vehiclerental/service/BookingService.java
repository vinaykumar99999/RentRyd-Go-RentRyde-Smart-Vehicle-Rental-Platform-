package com.vehiclerental.service;

import com.vehiclerental.dto.BookingDTO;
import com.vehiclerental.model.Booking;
import com.vehiclerental.model.Notification;
import com.vehiclerental.model.User;
import com.vehiclerental.model.Vehicle;
import com.vehiclerental.repository.BookingRepository;
import com.vehiclerental.repository.UserRepository;
import com.vehiclerental.repository.VehicleRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.Objects;
import org.springframework.lang.NonNull;

@Service
public class BookingService {
    @Autowired
    private BookingRepository bookingRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private VehicleRepository vehicleRepository;
    
    @Autowired
    private NotificationService notificationService;

    private static final BigDecimal TAX_RATE = new BigDecimal("0.18");

    // Exception for access denied
    public static class AccessDeniedException extends RuntimeException {
        public AccessDeniedException(String message) {
            super(message);
        }
    }

    /**
     * Validate that the booking belongs to a vehicle owned by the given admin
     * @throws AccessDeniedException if booking doesn't belong to admin
     */
    public void validateOwnership(@NonNull Long bookingId, @NonNull Long adminId) {
        Booking booking = bookingRepository.findById(bookingId)
            .orElseThrow(() -> new IllegalArgumentException("Booking not found"));
        
        // If vehicle has no owner, allow access (for backwards compatibility with legacy data)
        // If vehicle has owner, check if it matches the admin
        if (booking.getVehicle() != null && booking.getVehicle().getOwner() != null && 
            !booking.getVehicle().getOwner().getId().equals(adminId)) {
            throw new AccessDeniedException("Access denied: You do not own the vehicle for this booking");
        }
    }

    /**
     * Check if booking belongs to a vehicle owned by admin
     * @return true if booking belongs to admin's vehicle, false otherwise
     */
    public boolean isBookingOwner(@NonNull Long bookingId, @NonNull Long adminId) {
        Optional<Booking> bookingOpt = bookingRepository.findById(bookingId);
        if (bookingOpt.isEmpty()) {
            return false;
        }
        Booking booking = bookingOpt.get();
        // If vehicle has no owner, return true (for backwards compatibility)
        if (booking.getVehicle() == null || booking.getVehicle().getOwner() == null) {
            return true;
        }
        return booking.getVehicle().getOwner().getId().equals(adminId);
    }

    public BookingDTO createBooking(BookingDTO bookingDTO) {
        if (bookingDTO == null || bookingDTO.getUserId() == null || bookingDTO.getVehicleId() == null) {
            throw new IllegalArgumentException("Invalid booking data: missing required fields");
        }
        Long userId = Objects.requireNonNull(bookingDTO.getUserId());
        Long vehicleId = Objects.requireNonNull(bookingDTO.getVehicleId());
        Optional<User> userOptional = userRepository.findById(userId);
        Optional<Vehicle> vehicleOptional = vehicleRepository.findById(vehicleId);

        if (userOptional.isEmpty()) {
            throw new IllegalArgumentException("User not found with ID: " + userId);
        }
        if (vehicleOptional.isEmpty()) {
            throw new IllegalArgumentException("Vehicle not found with ID: " + vehicleId);
        }

        // Check for date overlap with existing bookings
        List<Booking> overlappingBookings = bookingRepository.findOverlappingBookings(
            vehicleId, 
            bookingDTO.getStartDate(), 
            bookingDTO.getEndDate()
        );
        
        if (!overlappingBookings.isEmpty()) {
            // Vehicle is already booked for these dates
            throw new IllegalStateException("Vehicle is not available for the selected dates");
        }

        User user = userOptional.get();
        Vehicle vehicle = vehicleOptional.get();

        Booking booking = new Booking();
        booking.setUser(user);
        booking.setVehicle(vehicle);
        booking.setStartDate(bookingDTO.getStartDate());
        booking.setEndDate(bookingDTO.getEndDate());
        booking.setPickupLocation(bookingDTO.getPickupLocation());
        booking.setDropoffLocation(bookingDTO.getDropoffLocation());

        long numberOfDays = ChronoUnit.DAYS.between(bookingDTO.getStartDate(), bookingDTO.getEndDate()) + 1;
        booking.setNumberOfDays((int) numberOfDays);
        booking.setDailyRate(vehicle.getDailyRate());

        BigDecimal subtotal = vehicle.getDailyRate().multiply(new BigDecimal(numberOfDays));
        BigDecimal tax = subtotal.multiply(TAX_RATE);
        BigDecimal total = subtotal.add(tax);

        booking.setSubtotal(subtotal);
        booking.setTaxAmount(tax);
        booking.setTotalAmount(total);
        booking.setStatus(Booking.BookingStatus.PENDING);
        booking.setCreatedAt(LocalDateTime.now());

        Booking savedBooking = bookingRepository.save(booking);
        
        // Notify admins about new booking
        try {
            List<User> admins = userRepository.findByRole(User.UserRole.ADMIN);
            admins.addAll(userRepository.findByRole(User.UserRole.SUPER_ADMIN));
            admins.addAll(userRepository.findByRole(User.UserRole.ADMIN_VEHICLE_OWNER));
            
            String vehicleName = vehicle.getName();
            String message = String.format(
                "New booking request for %s (ID: %d) from %s to %s. Total: ₹%.2f. Please review and approve.",
                vehicleName != null ? vehicleName : "Vehicle",
                savedBooking.getId(),
                booking.getStartDate(),
                booking.getEndDate(),
                savedBooking.getTotalAmount() != null ? savedBooking.getTotalAmount() : BigDecimal.ZERO
            );
            
            for (User admin : admins) {
                notificationService.createNotification(
                    admin.getId(),
                    "New Booking Request",
                    message,
                    Notification.NotificationType.BOOKING_STATUS_CHANGED
                );
            }
        } catch (Exception e) {
            System.err.println("Failed to send new booking notification to admins: " + e.getMessage());
        }
        
        return convertToDTO(savedBooking);
    }

    public List<BookingDTO> getBookingsByUserId(@NonNull Long userId) {
        return bookingRepository.findByUserId(userId).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public Optional<BookingDTO> getBookingById(@NonNull Long id) {
        return bookingRepository.findById(id).map(this::convertToDTO);
    }

    public BookingDTO updateBookingStatus(@NonNull Long id, String status) {
        Optional<Booking> bookingOptional = bookingRepository.findById(id);
        if (bookingOptional.isEmpty()) {
            return null;
        }

        Booking booking = bookingOptional.get();
        booking.setStatus(Booking.BookingStatus.valueOf(status));
        Booking updatedBooking = bookingRepository.save(booking);
        return convertToDTO(updatedBooking);
    }

    public boolean cancelBooking(@NonNull Long id) {
        Optional<Booking> bookingOptional = bookingRepository.findById(id);
        if (bookingOptional.isEmpty()) {
            return false;
        }

        Booking booking = bookingOptional.get();
        booking.setStatus(Booking.BookingStatus.CANCELLED);
        bookingRepository.save(booking);
        
        // Send notification to admins about cancellation
        try {
            List<User> admins = userRepository.findByRole(User.UserRole.ADMIN);
            admins.addAll(userRepository.findByRole(User.UserRole.SUPER_ADMIN));
            admins.addAll(userRepository.findByRole(User.UserRole.ADMIN_VEHICLE_OWNER));
            
            String vehicleName = booking.getVehicle().getName();
            String message = String.format(
                "Booking (ID: %d) for %s from %s to %s has been cancelled by the customer.",
                booking.getId(),
                vehicleName != null ? vehicleName : "Vehicle",
                booking.getStartDate(),
                booking.getEndDate()
            );
            
            for (User admin : admins) {
                notificationService.createNotification(
                    admin.getId(),
                    "Booking Cancelled by Customer",
                    message,
                    Notification.NotificationType.BOOKING_CANCELLED
                );
            }
        } catch (Exception e) {
            System.err.println("Failed to send cancellation notification to admins: " + e.getMessage());
        }
        
        return true;
    }

    public List<BookingDTO> getAllBookings() {
        return bookingRepository.findAll().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public List<BookingDTO> getPendingBookings() {
        return bookingRepository.findByStatus(Booking.BookingStatus.PENDING).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    /**
     * Get all pending bookings (for Super Admin)
     */
    public List<BookingDTO> getAllPendingBookings() {
        return bookingRepository.findByStatus(Booking.BookingStatus.PENDING).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    /**
     * Get pending bookings for vehicles owned by a specific admin
     */
    public List<BookingDTO> getPendingBookingsByOwnerId(@NonNull Long adminId) {
        return bookingRepository.findPendingBookingsByVehicleOwnerId(adminId).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    /**
     * Get all bookings for vehicles owned by a specific admin
     */
    public List<BookingDTO> getBookingsByOwnerId(@NonNull Long adminId) {
        return bookingRepository.findByVehicleOwnerId(adminId).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public BookingDTO approveBooking(@NonNull Long id) {
        Optional<Booking> bookingOptional = bookingRepository.findById(id);
        if (bookingOptional.isEmpty()) {
            return null;
        }

        Booking booking = bookingOptional.get();
        // Only approve PENDING bookings
        if (booking.getStatus() != Booking.BookingStatus.PENDING) {
            return null;
        }
        
        // Validate booking has required relationships
        if (booking.getVehicle() == null || booking.getUser() == null) {
            return null;
        }

        booking.setStatus(Booking.BookingStatus.CONFIRMED);
        Booking updatedBooking = bookingRepository.save(booking);
        
        // Send notification to customer
        try {
            String vehicleName = booking.getVehicle().getName();
            Long vehicleId = booking.getVehicle().getId();
            Long userId = booking.getUser().getId();
            String message = String.format(
                "Your booking for %s (ID: %d) from %s to %s has been approved! Total amount: ₹%.2f. Please proceed with payment.",
                vehicleName != null ? vehicleName : "Vehicle",
                booking.getId(),
                booking.getStartDate(),
                booking.getEndDate(),
                booking.getTotalAmount() != null ? booking.getTotalAmount() : java.math.BigDecimal.ZERO
            );
            notificationService.createNotificationWithDetails(
                userId,
                "Booking Approved",
                message,
                Notification.NotificationType.BOOKING_STATUS_CHANGED,
                vehicleId,
                booking.getId(),
                null
            );
        } catch (Exception e) {
            System.err.println("Failed to send booking approval notification: " + e.getMessage());
        }
        
        return convertToDTO(updatedBooking);
    }

    public BookingDTO declineBooking(@NonNull Long id) {
        Optional<Booking> bookingOptional = bookingRepository.findById(id);
        if (bookingOptional.isEmpty()) {
            return null;
        }

        Booking booking = bookingOptional.get();
        // Only decline PENDING bookings
        if (booking.getStatus() != Booking.BookingStatus.PENDING) {
            return null;
        }
        
        // Validate booking has required relationships
        if (booking.getVehicle() == null || booking.getUser() == null) {
            return null;
        }

        booking.setStatus(Booking.BookingStatus.CANCELLED);
        Booking updatedBooking = bookingRepository.save(booking);
        
        // Send notification to customer
        try {
            String vehicleName = booking.getVehicle().getName();
            Long vehicleId = booking.getVehicle().getId();
            Long userId = booking.getUser().getId();
            String message = String.format(
                "Your booking for %s (ID: %d) from %s to %s has been declined. Please contact support for more information.",
                vehicleName != null ? vehicleName : "Vehicle",
                booking.getId(),
                booking.getStartDate(),
                booking.getEndDate()
            );
            notificationService.createNotificationWithDetails(
                userId,
                "Booking Declined",
                message,
                Notification.NotificationType.BOOKING_STATUS_CHANGED,
                vehicleId,
                booking.getId(),
                null
            );
        } catch (Exception e) {
            System.err.println("Failed to send booking decline notification: " + e.getMessage());
        }
        
        return convertToDTO(updatedBooking);
    }

    public BookingDTO convertToDTO(@NonNull Booking booking) {
        // Build user name from first and last name
        String userName = "";
        if (booking.getUser() != null) {
            String firstName = booking.getUser().getFirstName();
            String lastName = booking.getUser().getLastName();
            if (firstName != null && !firstName.isEmpty()) {
                userName = firstName;
                if (lastName != null && !lastName.isEmpty()) {
                    userName += " " + lastName;
                }
            }
            if (userName.isEmpty()) {
                userName = booking.getUser().getEmail(); // Fallback to email
            }
        }
        
        // Build owner name (vehicle owner admin)
        Long ownerId = null;
        String ownerName = null;
        if (booking.getVehicle() != null && booking.getVehicle().getOwner() != null) {
            ownerId = booking.getVehicle().getOwner().getId();
            String firstName = booking.getVehicle().getOwner().getFirstName();
            String lastName = booking.getVehicle().getOwner().getLastName();
            if (firstName != null && !firstName.isEmpty()) {
                ownerName = firstName;
                if (lastName != null && !lastName.isEmpty()) {
                    ownerName += " " + lastName;
                }
            }
            if (ownerName == null || ownerName.isEmpty()) {
                ownerName = booking.getVehicle().getOwner().getEmail(); // Fallback to email
            }
        }
        
        return new BookingDTO(
                booking.getId(),
                booking.getUser().getId(),
                userName,
                booking.getVehicle().getId(),
                booking.getVehicle().getName(),
                ownerId,
                ownerName,
                booking.getStartDate(),
                booking.getEndDate(),
                booking.getPickupLocation(),
                booking.getDropoffLocation(),
                booking.getNumberOfDays(),
                booking.getDailyRate(),
                booking.getSubtotal(),
                booking.getTaxAmount(),
                booking.getTotalAmount(),
                booking.getStatus().toString(),
                booking.getCreatedAt()
        );
    }
}
