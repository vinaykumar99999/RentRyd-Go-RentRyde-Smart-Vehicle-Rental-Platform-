package com.vehiclerental.service;

import com.vehiclerental.dto.BookingDTO;
import com.vehiclerental.model.Booking;
import com.vehiclerental.model.Payment;
import com.vehiclerental.repository.BookingRepository;
import com.vehiclerental.repository.PaymentRepository;
import com.vehiclerental.repository.UserRepository;
import com.vehiclerental.repository.VehicleRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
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
                .map(booking -> bookingService.convertToDTO(booking))
                .collect(Collectors.toList());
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
}
