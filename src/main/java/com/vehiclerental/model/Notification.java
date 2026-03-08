package com.vehiclerental.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "notifications")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Notification {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(nullable = false)
    private String title;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String message;

    @Enumerated(EnumType.STRING)
    @Column(columnDefinition = "ENUM('VEHICLE_DELETED', 'VEHICLE_MAINTENANCE', 'BOOKING_CANCELLED', 'BOOKING_CONFIRMED', 'REFUND_PROCESSED', 'SYSTEM') DEFAULT 'SYSTEM'")
    private NotificationType type = NotificationType.SYSTEM;

    @Column(name = "is_read", nullable = false)
    private Boolean isRead = false;

    @Column(name = "related_vehicle_id")
    private Long relatedVehicleId;

    @Column(name = "related_booking_id")
    private Long relatedBookingId;

    @Column(name = "refund_amount")
    private java.math.BigDecimal refundAmount;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }

    public enum NotificationType {
        VEHICLE_DELETED,      // When admin deletes a vehicle
        VEHICLE_MAINTENANCE,  // When admin sets vehicle to maintenance
        BOOKING_CANCELLED,    // When a booking is cancelled due to vehicle deletion/maintenance
        BOOKING_CONFIRMED,   // When a booking is confirmed
        REFUND_PROCESSED,    // When a refund is processed
        SYSTEM               // General system notifications
    }
}
