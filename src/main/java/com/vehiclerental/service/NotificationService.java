package com.vehiclerental.service;

import com.vehiclerental.dto.NotificationDTO;
import com.vehiclerental.model.Notification;
import com.vehiclerental.model.User;
import com.vehiclerental.repository.NotificationRepository;
import com.vehiclerental.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class NotificationService {
    
    @Autowired
    private NotificationRepository notificationRepository;
    
    @Autowired
    private UserRepository userRepository;
    
    /**
     * Create a notification for a user
     */
    @Transactional
    public NotificationDTO createNotification(@NonNull Long userId, @NonNull String title, 
                                                @NonNull String message, @NonNull Notification.NotificationType type) {
        Optional<User> userOptional = userRepository.findById(userId);
        if (userOptional.isEmpty()) {
            throw new IllegalArgumentException("User not found with id: " + userId);
        }
        
        Notification notification = new Notification();
        notification.setUser(userOptional.get());
        notification.setTitle(title);
        notification.setMessage(message);
        notification.setType(type);
        notification.setIsRead(false);
        
        Notification saved = notificationRepository.save(notification);
        return convertToDTO(saved);
    }
    
    /**
     * Create a notification with related vehicle/booking info
     */
    @Transactional
    public NotificationDTO createNotificationWithDetails(@NonNull Long userId, @NonNull String title,
                                                          @NonNull String message, @NonNull Notification.NotificationType type,
                                                          Long relatedVehicleId, Long relatedBookingId, BigDecimal refundAmount) {
        Optional<User> userOptional = userRepository.findById(userId);
        if (userOptional.isEmpty()) {
            throw new IllegalArgumentException("User not found with id: " + userId);
        }
        
        Notification notification = new Notification();
        notification.setUser(userOptional.get());
        notification.setTitle(title);
        notification.setMessage(message);
        notification.setType(type);
        notification.setIsRead(false);
        notification.setRelatedVehicleId(relatedVehicleId);
        notification.setRelatedBookingId(relatedBookingId);
        notification.setRefundAmount(refundAmount);
        
        Notification saved = notificationRepository.save(notification);
        return convertToDTO(saved);
    }
    
    /**
     * Get all notifications for a user
     */
    public List<NotificationDTO> getNotificationsForUser(@NonNull Long userId) {
        return notificationRepository.findByUserIdOrderByCreatedAtDesc(userId)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    /**
     * Get unread notifications for a user
     */
    public List<NotificationDTO> getUnreadNotificationsForUser(@NonNull Long userId) {
        return notificationRepository.findByUserIdAndIsReadFalseOrderByCreatedAtDesc(userId)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    /**
     * Get count of unread notifications for a user
     */
    public long getUnreadCount(@NonNull Long userId) {
        return notificationRepository.countByUserIdAndIsReadFalse(userId);
    }
    
    /**
     * Mark a notification as read
     */
    @Transactional
    public NotificationDTO markAsRead(@NonNull Long notificationId) {
        Optional<Notification> notificationOptional = notificationRepository.findById(notificationId);
        if (notificationOptional.isEmpty()) {
            return null;
        }
        
        Notification notification = notificationOptional.get();
        notification.setIsRead(true);
        Notification saved = notificationRepository.save(notification);
        return convertToDTO(saved);
    }
    
    /**
     * Mark all notifications as read for a user
     */
    @Transactional
    public void markAllAsRead(@NonNull Long userId) {
        notificationRepository.markAllAsReadByUserId(userId);
    }
    
    /**
     * Delete a notification
     */
    @Transactional
    public boolean deleteNotification(@NonNull Long notificationId) {
        if (notificationRepository.existsById(notificationId)) {
            notificationRepository.deleteById(notificationId);
            return true;
        }
        return false;
    }
    
    /**
     * Get notification by id
     */
    public Optional<NotificationDTO> getNotificationById(@NonNull Long notificationId) {
        return notificationRepository.findById(notificationId).map(this::convertToDTO);
    }
    
    private NotificationDTO convertToDTO(@NonNull Notification notification) {
        return new NotificationDTO(
                notification.getId(),
                notification.getUser().getId(),
                notification.getUser().getEmail(),
                notification.getTitle(),
                notification.getMessage(),
                notification.getType().name(),
                notification.getIsRead(),
                notification.getRelatedVehicleId(),
                notification.getRelatedBookingId(),
                notification.getRefundAmount(),
                notification.getCreatedAt()
        );
    }
}
