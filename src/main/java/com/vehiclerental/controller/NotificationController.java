package com.vehiclerental.controller;

import com.vehiclerental.dto.ApiResponse;
import com.vehiclerental.dto.NotificationDTO;
import com.vehiclerental.model.User;
import com.vehiclerental.service.NotificationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.lang.NonNull;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {
    
    @Autowired
    private NotificationService notificationService;
    
    /**
     * Get all notifications for the authenticated user
     */
    @GetMapping
    @PreAuthorize("hasAnyRole('CUSTOMER', 'ADMIN', 'ADMIN_VEHICLE_OWNER', 'SUPER_ADMIN')")
    @SuppressWarnings("all")
    public ResponseEntity<ApiResponse<List<NotificationDTO>>> getMyNotifications(@AuthenticationPrincipal User user) {
        if (user == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(ApiResponse.error("Unauthorized", "User not authenticated"));
        }
        
        List<NotificationDTO> notifications = notificationService.getNotificationsForUser(user.getId());
        return ResponseEntity.ok(ApiResponse.success("Notifications retrieved successfully", notifications));
    }
    
    /**
     * Get unread notifications for the authenticated user
     */
    @GetMapping("/unread")
    @PreAuthorize("hasAnyRole('CUSTOMER', 'ADMIN', 'ADMIN_VEHICLE_OWNER', 'SUPER_ADMIN')")
    @SuppressWarnings("all")
    public ResponseEntity<ApiResponse<List<NotificationDTO>>> getUnreadNotifications(@AuthenticationPrincipal User user) {
        if (user == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(ApiResponse.error("Unauthorized", "User not authenticated"));
        }
        
        List<NotificationDTO> notifications = notificationService.getUnreadNotificationsForUser(user.getId());
        return ResponseEntity.ok(ApiResponse.success("Unread notifications retrieved successfully", notifications));
    }
    
    /**
     * Get count of unread notifications
     */
    @GetMapping("/unread-count")
    @PreAuthorize("hasAnyRole('CUSTOMER', 'ADMIN', 'ADMIN_VEHICLE_OWNER', 'SUPER_ADMIN')")
    @SuppressWarnings("all")
    public ResponseEntity<ApiResponse<Map<String, Long>>> getUnreadCount(@AuthenticationPrincipal User user) {
        if (user == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(ApiResponse.error("Unauthorized", "User not authenticated"));
        }
        
        long count = notificationService.getUnreadCount(user.getId());
        return ResponseEntity.ok(ApiResponse.success("Unread count retrieved", Map.of("count", count)));
    }
    
    /**
     * Mark a notification as read
     */
    @PutMapping("/{id}/read")
    @PreAuthorize("hasAnyRole('CUSTOMER', 'ADMIN', 'ADMIN_VEHICLE_OWNER', 'SUPER_ADMIN')")
    public ResponseEntity<ApiResponse<NotificationDTO>> markAsRead(@PathVariable @NonNull Long id) {
        NotificationDTO notification = notificationService.markAsRead(id);
        if (notification == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(ApiResponse.error("Notification not found", "Notification with id " + id + " not found"));
        }
        return ResponseEntity.ok(ApiResponse.success("Notification marked as read", notification));
    }
    
    /**
     * Mark all notifications as read
     */
    @PutMapping("/read-all")
    @PreAuthorize("hasAnyRole('CUSTOMER', 'ADMIN', 'ADMIN_VEHICLE_OWNER', 'SUPER_ADMIN')")
    @SuppressWarnings("all")
    public ResponseEntity<ApiResponse<String>> markAllAsRead(@AuthenticationPrincipal User user) {
        if (user == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(ApiResponse.error("Unauthorized", "User not authenticated"));
        }
        
        notificationService.markAllAsRead(user.getId());
        return ResponseEntity.ok(ApiResponse.success("All notifications marked as read", "Success"));
    }
    
    /**
     * Delete a notification
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('CUSTOMER', 'ADMIN', 'ADMIN_VEHICLE_OWNER', 'SUPER_ADMIN')")
    public ResponseEntity<ApiResponse<String>> deleteNotification(@PathVariable @NonNull Long id) {
        if (notificationService.deleteNotification(id)) {
            return ResponseEntity.ok(ApiResponse.success("Notification deleted successfully", "Notification deleted"));
        }
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(ApiResponse.error("Notification not found", "Notification with id " + id + " not found"));
    }
}
