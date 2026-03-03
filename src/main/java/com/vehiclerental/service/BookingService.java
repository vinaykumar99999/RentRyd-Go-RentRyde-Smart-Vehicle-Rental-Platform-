package com.vehiclerental.service;

import com.vehiclerental.dto.BookingDTO;
import com.vehiclerental.model.Booking;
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
import org.springframework.lang.NonNull;

@Service
public class BookingService {
    @Autowired
    private BookingRepository bookingRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private VehicleRepository vehicleRepository;

    private static final BigDecimal TAX_RATE = new BigDecimal("0.18");

    public BookingDTO createBooking(@NonNull BookingDTO bookingDTO) {
        Optional<User> userOptional = userRepository.findById(bookingDTO.getUserId());
        Optional<Vehicle> vehicleOptional = vehicleRepository.findById(bookingDTO.getVehicleId());

        if (userOptional.isEmpty() || vehicleOptional.isEmpty()) {
            return null;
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
        return true;
    }

    public List<BookingDTO> getAllBookings() {
        return bookingRepository.findAll().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public BookingDTO convertToDTO(@NonNull Booking booking) {
        return new BookingDTO(
                booking.getId(),
                booking.getUser().getId(),
                booking.getVehicle().getId(),
                booking.getVehicle().getName(),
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
