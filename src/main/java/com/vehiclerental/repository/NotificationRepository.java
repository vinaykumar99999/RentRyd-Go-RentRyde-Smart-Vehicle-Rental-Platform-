package com.vehiclerental.repository;

import com.vehiclerental.model.Notification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface NotificationRepository extends JpaRepository<Notification, Long> {
    
    // Find all notifications for a user, ordered by most recent first
    List<Notification> findByUserIdOrderByCreatedAtDesc(Long userId);
    
    // Find unread notifications for a user
    List<Notification> findByUserIdAndIsReadFalseOrderByCreatedAtDesc(Long userId);
    
    // Count unread notifications for a user
    long countByUserIdAndIsReadFalse(Long userId);
    
    // Find notifications by type for a user
    List<Notification> findByUserIdAndTypeOrderByCreatedAtDesc(Long userId, Notification.NotificationType type);
    
    // Find notifications related to a specific vehicle
    List<Notification> findByRelatedVehicleIdOrderByCreatedAtDesc(Long vehicleId);
    
    // Find notifications related to a specific booking
    List<Notification> findByRelatedBookingIdOrderByCreatedAtDesc(Long bookingId);
    
    // Find admin request notifications (for superadmin)
    List<Notification> findByTypeAndRequestStatusOrderByCreatedAtDesc(
        Notification.NotificationType type, Notification.RequestStatus requestStatus);

    // Find pending admin request notifications
    List<Notification> findByTypeAndRequestStatus(Notification.NotificationType type, Notification.RequestStatus requestStatus);
    
    // Mark all notifications as read for a user
    @Modifying
    @Query("UPDATE Notification n SET n.isRead = true WHERE n.user.id = :userId AND n.isRead = false")
    void markAllAsReadByUserId(@Param("userId") Long userId);
}
