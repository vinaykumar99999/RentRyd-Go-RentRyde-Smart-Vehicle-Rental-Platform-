package com.vehiclerental.service;

import com.vehiclerental.dto.BookingDTO;
import com.vehiclerental.dto.PaymentDTO;
import com.vehiclerental.model.Booking;
import com.vehiclerental.model.Notification;
import com.vehiclerental.model.Payment;
import com.vehiclerental.model.User;
import com.vehiclerental.model.Vehicle;
import com.vehiclerental.repository.BookingRepository;
import com.vehiclerental.repository.PaymentRepository;
import com.vehiclerental.repository.UserRepository;
import com.vehiclerental.repository.VehicleRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class AdminService {
    @Autowired
    private UserRepository userRepository;

    @Autowired
    private VehicleRepository vehicleRepository;

    @Autowired
    private BookingRepository bookingRepository;

    @Autowired
    private PaymentRepository paymentRepository;

    @Autowired
    private BookingService bookingService;

    @Autowired
    private NotificationService notificationService;

    // Exception for access denied
    public static class AccessDeniedException extends RuntimeException {
        public AccessDeniedException(String message) {
            super(message);
        }
    }

    /**
     * Check if user is a Super Admin
     */
    public boolean isSuperAdmin(User user) {
        return user != null && user.getRole() == User.UserRole.SUPER_ADMIN;
    }

    /**
     * Validate that the booking belongs to a vehicle owned by the given admin
     * Super Admins cannot modify bookings - they can only view
     */
    private void validateBookingOwnership(@NonNull Long bookingId, @NonNull Long adminId, boolean isSuperAdmin) {
        if (isSuperAdmin) {
            throw new AccessDeniedException("Access denied: Super Admin cannot modify bookings");
        }
        
        Booking booking = bookingRepository.findById(bookingId)
            .orElseThrow(() -> new IllegalArgumentException("Booking not found"));
        
        // If vehicle has no owner, allow access (for backwards compatibility with legacy data)
        // If vehicle has owner, check if it matches the admin
        if (booking.getVehicle() != null && booking.getVehicle().getOwner() != null && 
            !booking.getVehicle().getOwner().getId().equals(adminId)) {
            throw new AccessDeniedException("Access denied: You do not own the vehicle for this booking");
        }
    }

    public Map<String, Object> getDashboardStats(@NonNull Long adminId, boolean isSuperAdmin) {
        Map<String, Object> stats = new HashMap<>();
        
        // Total users - always show for admins
        stats.put("totalUsers", userRepository.count());
        
        if (isSuperAdmin) {
            // Super Admin sees ALL platform data
            List<Vehicle> allVehicles = vehicleRepository.findAll();
            stats.put("totalVehicles", allVehicles.size());
            
            // Get all bookings
            List<Booking> allBookings = bookingRepository.findAll();
            stats.put("totalBookings", allBookings.size());
            stats.put("pendingBookings", allBookings.stream()
                .filter(b -> b.getStatus() == Booking.BookingStatus.PENDING).count());
            stats.put("completedBookings", allBookings.stream()
                .filter(b -> b.getStatus() == Booking.BookingStatus.COMPLETED).count());
            
            // Calculate total revenue from all bookings
            BigDecimal totalRevenue = allBookings.stream()
                .filter(b -> b.getStatus() == Booking.BookingStatus.COMPLETED || b.getStatus() == Booking.BookingStatus.ACTIVE)
                .map(b -> b.getTotalAmount() != null ? b.getTotalAmount() : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
            stats.put("totalRevenue", totalRevenue);
            
            // Additional Super Admin stats
            stats.put("totalAdmins", userRepository.findAll().stream()
                .filter(u -> u.getRole() == User.UserRole.ADMIN || u.getRole() == User.UserRole.ADMIN_VEHICLE_OWNER)
                .count());
            stats.put("totalCustomers", userRepository.findAll().stream()
                .filter(u -> u.getRole() == User.UserRole.CUSTOMER)
                .count());
            
            return stats;
        }
        
        // Regular Admin - Get stats only for vehicles owned by this admin
        List<Vehicle> adminVehicles = vehicleRepository.findByOwnerId(adminId);
        stats.put("totalVehicles", adminVehicles.size());
        
        // Get bookings for admin's vehicles
        List<Booking> adminBookings = bookingRepository.findByVehicleOwnerId(adminId);
        stats.put("totalBookings", adminBookings.size());
        stats.put("pendingBookings", adminBookings.stream()
            .filter(b -> b.getStatus() == Booking.BookingStatus.PENDING).count());
        stats.put("completedBookings", adminBookings.stream()
            .filter(b -> b.getStatus() == Booking.BookingStatus.COMPLETED).count());
        
        // Calculate revenue from admin's bookings
        BigDecimal totalRevenue = adminBookings.stream()
            .filter(b -> b.getStatus() == Booking.BookingStatus.COMPLETED || b.getStatus() == Booking.BookingStatus.ACTIVE)
            .map(b -> b.getTotalAmount() != null ? b.getTotalAmount() : BigDecimal.ZERO)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        stats.put("totalRevenue", totalRevenue);
        
        return stats;
    }

    public List<BookingDTO> getAllBookings(@NonNull Long adminId, boolean isSuperAdmin) {
        if (isSuperAdmin) {
            // Super Admin sees ALL bookings
            return bookingRepository.findAll().stream()
                    .filter(booking -> booking != null)
                    .map(booking -> bookingService.convertToDTO(booking))
                    .filter(dto -> dto != null)
                    .collect(Collectors.toList());
        }
        
        // Return only bookings for vehicles owned by this admin
        return bookingRepository.findByVehicleOwnerId(adminId).stream()
                .filter(booking -> booking != null)
                .map(booking -> bookingService.convertToDTO(booking))
                .filter(dto -> dto != null)
                .collect(Collectors.toList());
    }

    public BookingDTO updateBookingStatus(@NonNull Long bookingId, String status, @NonNull Long adminId, boolean isSuperAdmin) {
        // Validate ownership first - this will also block Super Admins from modifying
        validateBookingOwnership(bookingId, adminId, isSuperAdmin);
        
        Optional<Booking> bookingOptional = bookingRepository.findById(bookingId);
        if (bookingOptional.isEmpty()) {
            return null;
        }

        try {
            Booking.BookingStatus newStatus = Booking.BookingStatus.valueOf(status.toUpperCase());
            Booking booking = bookingOptional.get();
            Booking.BookingStatus oldStatus = booking.getStatus();
            booking.setStatus(newStatus);
            Booking savedBooking = bookingRepository.save(booking);
            
            // Send notification to customer about status change
            try {
                String title = "Booking Status Updated";
                String message = String.format(
                    "Your booking for %s (ID: %d) status has been changed from %s to %s.",
                    booking.getVehicle().getName(),
                    booking.getId(),
                    oldStatus.toString(),
                    newStatus.toString()
                );
                notificationService.createNotificationWithDetails(
                    booking.getUser().getId(),
                    title,
                    message,
                    Notification.NotificationType.BOOKING_STATUS_CHANGED,
                    booking.getVehicle().getId(),
                    booking.getId(),
                    null
                );
            } catch (Exception e) {
                System.err.println("Failed to send booking status update notification: " + e.getMessage());
            }
            
            return bookingService.convertToDTO(savedBooking);
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    public List<PaymentDTO> getAllPayments(@NonNull Long adminId, boolean isSuperAdmin) {
        List<Payment> payments;
        
        if (isSuperAdmin) {
            // Super Admin sees ALL payments
            payments = paymentRepository.findAll();
        } else {
            // Return only payments for bookings of vehicles owned by this admin
            payments = paymentRepository.findByVehicleOwnerId(adminId);
        }
        
        // Initialize lazy associations to avoid LazyInitializationException
        for (Payment payment : payments) {
            if (payment.getBooking() != null) {
                payment.getBooking().getId();
            }
            if (payment.getUser() != null) {
                payment.getUser().getId();
            }
        }
        return payments.stream()
                .map(this::convertPaymentToDTO)
                .collect(Collectors.toList());
    }

    private PaymentDTO convertPaymentToDTO(Payment payment) {
        PaymentDTO dto = new PaymentDTO();
        dto.setId(payment.getId());
        dto.setBookingId(payment.getBooking() != null ? payment.getBooking().getId() : null);
        dto.setUserId(payment.getUser() != null ? payment.getUser().getId() : null);
        dto.setAmount(payment.getAmount());
        dto.setTaxAmount(payment.getTaxAmount());
        dto.setPaymentMethod(payment.getPaymentMethod());
        dto.setTransactionId(payment.getTransactionId());
        dto.setStatus(payment.getStatus() != null ? payment.getStatus().name() : null);
        dto.setPaymentDate(payment.getPaymentDate());
        return dto;
    }

    public Map<String, Object> getReports() {
        Map<String, Object> reports = new HashMap<>();
        
        List<Booking> allBookings = bookingRepository.findAll();
        BigDecimal totalRevenue = BigDecimal.ZERO;
        
        for (Booking booking : allBookings) {
            totalRevenue = totalRevenue.add(booking.getTotalAmount() != null ? booking.getTotalAmount() : BigDecimal.ZERO);
        }
        
        reports.put("totalRevenue", totalRevenue);
        reports.put("totalBookings", allBookings.size());
        reports.put("completedBookings", bookingRepository.findByStatus(Booking.BookingStatus.COMPLETED).size());
        reports.put("cancelledBookings", bookingRepository.findByStatus(Booking.BookingStatus.CANCELLED).size());
        reports.put("totalUsers", userRepository.count());
        reports.put("averageRevenuePerBooking", totalRevenue.divide(new BigDecimal(allBookings.size() > 0 ? allBookings.size() : 1), 2, java.math.RoundingMode.HALF_UP));
        
        return reports;
    }

    private BigDecimal calculateTotalRevenue() {
        List<Payment> payments = paymentRepository.findAll();
        return payments.stream()
                .map(Payment::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    // Super Admin methods for user management
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    public User getUserById(@NonNull Long userId) {
        Optional<User> userOptional = userRepository.findById(userId);
        return userOptional.orElse(null);
    }

    public User updateUser(@NonNull Long userId, Map<String, String> userData) {
        Optional<User> userOptional = userRepository.findById(userId);
        if (userOptional.isEmpty()) {
            return null;
        }

        User user = userOptional.get();
        // Cannot modify SUPER_ADMIN
        if (user.getRole() == User.UserRole.SUPER_ADMIN) {
            return null;
        }

        if (userData.containsKey("firstName")) {
            user.setFirstName(userData.get("firstName"));
        }
        if (userData.containsKey("lastName")) {
            user.setLastName(userData.get("lastName"));
        }
        if (userData.containsKey("email")) {
            user.setEmail(userData.get("email"));
        }
        if (userData.containsKey("phone")) {
            user.setPhone(userData.get("phone"));
        }
        if (userData.containsKey("address")) {
            user.setAddress(userData.get("address"));
        }

        return userRepository.save(user);
    }

    public boolean deleteUser(@NonNull Long userId) {
        Optional<User> userOptional = userRepository.findById(userId);
        if (userOptional.isEmpty()) {
            return false;
        }

        User user = userOptional.get();
        // Cannot delete SUPER_ADMIN
        if (user.getRole() == User.UserRole.SUPER_ADMIN) {
            return false;
        }

        userRepository.delete(user);
        return true;
    }

    public User updateUserRole(@NonNull Long userId, String role) {
        Optional<User> userOptional = userRepository.findById(userId);
        if (userOptional.isEmpty()) {
            return null;
        }

        User user = userOptional.get();
        // Cannot change SUPER_ADMIN role
        if (user.getRole() == User.UserRole.SUPER_ADMIN) {
            return null;
        }

        try {
            User.UserRole newRole = User.UserRole.valueOf(role);
            user.setRole(newRole);
            return userRepository.save(user);
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    public User promoteToAdmin(@NonNull Long userId) {
        Optional<User> userOptional = userRepository.findById(userId);
        if (userOptional.isEmpty()) {
            return null;
        }

        User user = userOptional.get();
        // Cannot promote SUPER_ADMIN
        if (user.getRole() == User.UserRole.SUPER_ADMIN) {
            return null;
        }

        user.setRole(User.UserRole.ADMIN);
        return userRepository.save(user);
    }

    public User demoteToCustomer(@NonNull Long userId) {
        Optional<User> userOptional = userRepository.findById(userId);
        if (userOptional.isEmpty()) {
            return null;
        }

        User user = userOptional.get();
        // Cannot demote SUPER_ADMIN
        if (user.getRole() == User.UserRole.SUPER_ADMIN) {
            return null;
        }

        user.setRole(User.UserRole.CUSTOMER);
        return userRepository.save(user);
    }

    @SuppressWarnings("all")
    public List<BookingDTO> getUserBookingHistory(@NonNull Long userId) {
        return bookingRepository.findByUserId(userId).stream()
                .filter(Objects::nonNull)
                .map(bookingService::convertToDTO)
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
    }
    
    /**
     * Send admin request to superadmin
     * Creates a notification for the superadmin
     */
    public Notification sendAdminRequest(@NonNull Long userId, String requestMessage) {
        System.out.println("[DEBUG] sendAdminRequest called for userId: " + userId + ", message: " + requestMessage);
        Optional<User> userOptional = userRepository.findById(userId);
        if (userOptional.isEmpty()) {
            System.out.println("[DEBUG] User not found");
            return null;
        }
        
        User user = userOptional.get();
        System.out.println("[DEBUG] User found: " + user.getEmail() + ", role: " + user.getRole());
        
        // Check if user is already an admin
        if (user.getRole() == User.UserRole.ADMIN || user.getRole() == User.UserRole.SUPER_ADMIN) {
            System.out.println("[DEBUG] User is already admin");
            return null;
        }
        
        // Find superadmin
        List<User> superAdmins = userRepository.findByRole(User.UserRole.SUPER_ADMIN);
        System.out.println("[DEBUG] Found " + superAdmins.size() + " superadmins");
        if (superAdmins.isEmpty()) {
            System.out.println("[DEBUG] No superadmin found!");
            return null;
        }
        
        User superAdmin = superAdmins.get(0);
        System.out.println("[DEBUG] Superadmin: " + superAdmin.getEmail());
        
        // Create notification for superadmin
        String title = "Admin Request";
        String message = String.format("User %s (%s) has requested to become an admin. Message: %s",
            user.getEmail(), user.getEmail(), requestMessage != null ? requestMessage : "No message");
        
        try {
            Notification notification = new Notification();
            notification.setUser(superAdmin);
            notification.setTitle(title);
            notification.setMessage(message);
            notification.setType(Notification.NotificationType.ADMIN_REQUEST);
            notification.setIsRead(false);
            notification.setRequestStatus(Notification.RequestStatus.PENDING);
            // Store the requesting user's ID for reliable lookup
            notification.setRelatedUserId(userId);
            
            Notification saved = notificationService.getNotificationRepository().save(notification);
            System.out.println("[DEBUG] Notification saved with id: " + saved.getId());
            return saved;
        } catch (Exception e) {
            System.err.println("[ERROR] Failed to create admin request notification: " + e.getMessage());
            e.printStackTrace();
            return null;
        }
    }
    
    /**
     * Approve admin request - promotes user to admin and notifies them
     */
    public boolean approveAdminRequest(@NonNull Long notificationId) {
        try {
            // Get the notification to find the requesting user
            Optional<com.vehiclerental.model.Notification> notifOpt = 
                notificationService.getNotificationRepository().findById(notificationId);
            
            if (notifOpt.isEmpty()) {
                return false;
            }
            
            com.vehiclerental.model.Notification notification = notifOpt.get();
            
            // Use relatedUserId for reliable user lookup
            Long requestingUserId = notification.getRelatedUserId();
            
            if (requestingUserId == null) {
                return false;
            }
            
            Optional<User> userOptional = userRepository.findById(requestingUserId);
            if (userOptional.isEmpty()) {
                return false;
            }
            
            User user = userOptional.get();
            
            // Update user role to ADMIN
            user.setRole(User.UserRole.ADMIN);
            userRepository.save(user);
            
            // Update notification status (for superadmin)
            notification.setRequestStatus(Notification.RequestStatus.APPROVED);
            notification.setType(Notification.NotificationType.ADMIN_REQUEST_APPROVED);
            notification.setTitle("Admin Request Approved");
            notification.setMessage("You have approved the admin request from " + user.getEmail());
            notificationService.getNotificationRepository().save(notification);
            
            // Create a NEW notification for the customer who requested
            notificationService.createNotificationWithDetails(
                requestingUserId,
                "Admin Request Approved",
                "Your request to become an admin has been approved! You now have admin privileges.",
                Notification.NotificationType.ADMIN_REQUEST_APPROVED,
                null,
                null,
                null
            );
            
            return true;
        } catch (Exception e) {
            System.err.println("Failed to approve admin request: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
    
    /**
     * Decline admin request and notify the user
     */
    public boolean declineAdminRequest(@NonNull Long notificationId) {
        try {
            Optional<com.vehiclerental.model.Notification> notifOpt = 
                notificationService.getNotificationRepository().findById(notificationId);
            
            if (notifOpt.isEmpty()) {
                return false;
            }
            
            com.vehiclerental.model.Notification notification = notifOpt.get();
            
            // Use relatedUserId for reliable user lookup
            Long requestingUserId = notification.getRelatedUserId();
            
            // Update original notification
            notification.setRequestStatus(Notification.RequestStatus.DECLINED);
            notification.setType(Notification.NotificationType.ADMIN_REQUEST_DECLINED);
            notification.setTitle("Admin Request Declined");
            notification.setMessage("You have declined the admin request");
            notificationService.getNotificationRepository().save(notification);
            
            // Create a NEW notification for the customer who requested
            if (requestingUserId != null) {
                notificationService.createNotificationWithDetails(
                    requestingUserId,
                    "Admin Request Declined",
                    "Your request to become a Vehicle Owner has been declined. You may submit another request later.",
                    Notification.NotificationType.ADMIN_REQUEST_DECLINED,
                    null,
                    null,
                    null
                );
            }
            
            return true;
        } catch (Exception e) {
            System.err.println("Failed to decline admin request: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
    
    // Kept for backward compatibility but no longer used internally
    private String extractEmailFromMessage(String message) {
        if (message == null) return null;
        // Extract email from message like "User email (email) has requested..."
        if (message.contains("(") && message.contains(")")) {
            int start = message.indexOf('(');
            int end = message.indexOf(')');
            if (start < end) {
                return message.substring(start + 1, end);
            }
        }
        // Try to find email pattern
        if (message.contains("@")) {
            int atIndex = message.indexOf('@');
            int start = message.lastIndexOf(' ', atIndex);
            int end = message.indexOf(' ', atIndex);
            if (start >= 0 && end > atIndex) {
                return message.substring(start + 1, end);
            }
        }
        return null;
    }
}
