package com.vehiclerental.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class BookingDTO {
    private Long id;
    private Long userId;
    private String userName;  // Customer name for admin/super admin views
    private Long vehicleId;
    private String vehicleName;
    private Long ownerId;     // Vehicle owner admin ID (for Super Admin view)
    private String ownerName; // Vehicle owner admin name (for Super Admin view)
    private LocalDate startDate;
    private LocalDate endDate;
    private String pickupLocation;
    private String dropoffLocation;
    private Integer numberOfDays;
    private BigDecimal dailyRate;
    private BigDecimal subtotal;
    private BigDecimal taxAmount;
    private BigDecimal totalAmount;
    private String status;
    private LocalDateTime createdAt;
}
