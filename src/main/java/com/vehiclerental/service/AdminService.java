package com.vehiclerental.service;

import com.vehiclerental.dto.BookingDTO;
import com.vehiclerental.dto.PaymentDTO;
import com.vehiclerental.model.Booking;
import com.vehiclerental.model.Payment;
import com.vehiclerental.model.User;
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

    public Map<String, Object> getDashboardStats() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalUsers", userRepository.count());
        stats.put("totalVehicles", vehicleRepository.count());
        stats.put("totalBookings", bookingRepository.count());
        stats.put("totalRevenue", calculateTotalRevenue());
        stats.put("pendingBookings", bookingRepository.findByStatus(Booking.BookingStatus.PENDING).size());
        stats.put("completedBookings", bookingRepository.findByStatus(Booking.BookingStatus.COMPLETED).size());
        return stats;
    }

    public List<BookingDTO> getAllBookings() {
        return bookingRepository.findAll().stream()
                .filter(booking -> booking != null)
                .map(booking -> {
                    if (booking == null) return null;
                    return bookingService.convertToDTO(booking);
                })
                .filter(dto -> dto != null)
                .collect(Collectors.toList());
    }

    public BookingDTO updateBookingStatus(@NonNull Long bookingId, String status) {
        Optional<Booking> bookingOptional = bookingRepository.findById(bookingId);
        if (bookingOptional.isEmpty()) {
            return null;
        }

        try {
            Booking.BookingStatus newStatus = Booking.BookingStatus.valueOf(status.toUpperCase());
            Booking booking = bookingOptional.get();
            booking.setStatus(newStatus);
            Booking savedBooking = bookingRepository.save(booking);
            return bookingService.convertToDTO(savedBooking);
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    public List<PaymentDTO> getAllPayments() {
        List<Payment> payments = paymentRepository.findAll();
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
}
