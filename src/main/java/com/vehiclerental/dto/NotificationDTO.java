package com.vehiclerental.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class NotificationDTO {
    private Long id;
    private Long userId;
    private String userEmail;
    private String title;
    private String message;
    private String type;
    private Boolean isRead;
    private Long relatedVehicleId;
    private Long relatedBookingId;
    private BigDecimal refundAmount;
    private String requestStatus;
    private Long relatedUserId;
    private LocalDateTime createdAt;
}
