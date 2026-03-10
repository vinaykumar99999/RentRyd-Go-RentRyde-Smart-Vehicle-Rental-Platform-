package com.vehiclerental.controller;

import com.vehiclerental.dto.ApiResponse;
import com.vehiclerental.dto.NotificationDTO;
import com.vehiclerental.model.Notification;
import com.vehiclerental.model.User;
import com.vehiclerental.repository.UserRepository;
import com.vehiclerental.service.AdminService;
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
    
    @Autowired
    private AdminService adminService;
    
    @Autowired
    private UserRepository userRepository;
    
    /**
     * Get all notifications for the authenticated user
     */
    @GetMapping
    @PreAuthorize("hasAnyRole('CUSTOMER', 'ADMIN', 'ADMIN_VEHICLE_OWNER', 'SUPER_ADMIN')")
    @SuppressWarnings("all")
    public ResponseEntity<ApiResponse<List<NotificationDTO>>> getMyNotifications(@AuthenticationPrincipal Object principal) {
        // Handle both User object and String (email) as principal
        String email;
        if (principal instanceof User) {
            email = ((User) principal).getEmail();
        } else if (principal instanceof String) {
            email = (String) principal;
        } else {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(ApiResponse.error("Unauthorized", "User not authenticated"));
        }
        
        if (email == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(ApiResponse.error("Unauthorized", "User not authenticated"));
        }
        
        // Get user from database using email
        var userOpt = notificationService.getUserByEmail(email);
        if (userOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(ApiResponse.error("Unauthorized", "User not found"));
        }
        
        List<NotificationDTO> notifications = notificationService.getNotificationsForUser(userOpt.get().getId());
        return ResponseEntity.ok(ApiResponse.success("Notifications retrieved successfully", notifications));
    }
    
    /**
     * Get all notifications for the authenticated user and mark them as read
     */
    @GetMapping("/fetch-and-read")
    @PreAuthorize("hasAnyRole('CUSTOMER', 'ADMIN', 'ADMIN_VEHICLE_OWNER', 'SUPER_ADMIN')")
    @SuppressWarnings("all")
    public ResponseEntity<ApiResponse<List<NotificationDTO>>> getNotificationsAndMarkAsRead(@AuthenticationPrincipal Object principal) {
        // Handle both User object and String (email) as principal
        String email;
        if (principal instanceof User) {
            email = ((User) principal).getEmail();
        } else if (principal instanceof String) {
            email = (String) principal;
        } else {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(ApiResponse.error("Unauthorized", "User not authenticated"));
        }
        
        if (email == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(ApiResponse.error("Unauthorized", "User not authenticated"));
        }
        
        // Get user from database using email
        var userOpt = notificationService.getUserByEmail(email);
        if (userOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(ApiResponse.error("Unauthorized", "User not found"));
        }
        
        // Mark all notifications as read
        notificationService.markAllAsRead(userOpt.get().getId());
        
        List<NotificationDTO> notifications = notificationService.getNotificationsForUser(userOpt.get().getId());
        return ResponseEntity.ok(ApiResponse.success("Notifications retrieved and marked as read", notifications));
    }
    
    /**
     * Get unread notifications for the authenticated user
     */
    @GetMapping("/unread")
    @PreAuthorize("hasAnyRole('CUSTOMER', 'ADMIN', 'ADMIN_VEHICLE_OWNER', 'SUPER_ADMIN')")
    @SuppressWarnings("all")
    public ResponseEntity<ApiResponse<List<NotificationDTO>>> getUnreadNotifications(@AuthenticationPrincipal Object principal) {
        // Handle both User object and String (email) as principal
        String email;
        if (principal instanceof User) {
            email = ((User) principal).getEmail();
        } else if (principal instanceof String) {
            email = (String) principal;
        } else {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(ApiResponse.error("Unauthorized", "User not authenticated"));
        }
        
        if (email == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(ApiResponse.error("Unauthorized", "User not authenticated"));
        }
        
        var userOpt = notificationService.getUserByEmail(email);
        if (userOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(ApiResponse.error("Unauthorized", "User not found"));
        }
        
        List<NotificationDTO> notifications = notificationService.getUnreadNotificationsForUser(userOpt.get().getId());
        return ResponseEntity.ok(ApiResponse.success("Unread notifications retrieved successfully", notifications));
    }
    
    /**
     * Get count of unread notifications
     */
    @GetMapping("/unread-count")
    @PreAuthorize("hasAnyRole('CUSTOMER', 'ADMIN', 'ADMIN_VEHICLE_OWNER', 'SUPER_ADMIN')")
    @SuppressWarnings("all")
    public ResponseEntity<ApiResponse<Map<String, Long>>> getUnreadCount(@AuthenticationPrincipal Object principal) {
        // Handle both User object and String (email) as principal
        String email;
        if (principal instanceof User) {
            email = ((User) principal).getEmail();
        } else if (principal instanceof String) {
            email = (String) principal;
        } else {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(ApiResponse.error("Unauthorized", "User not authenticated"));
        }
        
        if (email == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(ApiResponse.error("Unauthorized", "User not authenticated"));
        }
        
        var userOpt = notificationService.getUserByEmail(email);
        if (userOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(ApiResponse.error("Unauthorized", "User not found"));
        }
        
        long count = notificationService.getUnreadCount(userOpt.get().getId());
        return ResponseEntity.ok(ApiResponse.success("Unread count retrieved", Map.of("count", count)));
    }
    
    /**
     * Mark a notification as read
     */
    @PutMapping("/{id}/read")
    @PreAuthorize("hasAnyRole('CUSTOMER', 'ADMIN', 'ADMIN_VEHICLE_OWNER', 'SUPER_ADMIN')")
    @SuppressWarnings("all")
    public ResponseEntity<ApiResponse<NotificationDTO>> markAsRead(@PathVariable @NonNull Long id,
                                                                   @AuthenticationPrincipal Object principal) {
        // Handle both User object and String (email) as principal
        String email;
        if (principal instanceof User) {
            email = ((User) principal).getEmail();
        } else if (principal instanceof String) {
            email = (String) principal;
        } else {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(ApiResponse.error("Unauthorized", "User not authenticated"));
        }
        
        if (email == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(ApiResponse.error("Unauthorized", "User not authenticated"));
        }
        
        var userOpt = notificationService.getUserByEmail(email);
        if (userOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(ApiResponse.error("Unauthorized", "User not found"));
        }
        
        Long userId = userOpt.get().getId();
        
        // First verify ownership
        var notificationOpt = notificationService.getNotificationById(id);
        if (notificationOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(ApiResponse.error("Notification not found", "Notification with id " + id + " not found"));
        }
        
        NotificationDTO notification = notificationOpt.get();
        // Check if the notification belongs to the authenticated user
        if (!notification.getUserId().equals(userId)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(ApiResponse.error("Access denied", "You don't have permission to modify this notification"));
        }
        
        NotificationDTO updated = notificationService.markAsRead(id);
        if (updated == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(ApiResponse.error("Failed", "Could not mark notification as read"));
        }
        return ResponseEntity.ok(ApiResponse.success("Notification marked as read", updated));
    }
    
    /**
     * Mark all notifications as read
     */
    @PutMapping("/read-all")
    @PreAuthorize("hasAnyRole('CUSTOMER', 'ADMIN', 'ADMIN_VEHICLE_OWNER', 'SUPER_ADMIN')")
    @SuppressWarnings("all")
    public ResponseEntity<ApiResponse<String>> markAllAsRead(@AuthenticationPrincipal Object principal) {
        // Handle both User object and String (email) as principal
        String email;
        if (principal instanceof User) {
            email = ((User) principal).getEmail();
        } else if (principal instanceof String) {
            email = (String) principal;
        } else {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(ApiResponse.error("Unauthorized", "User not authenticated"));
        }
        
        if (email == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(ApiResponse.error("Unauthorized", "User not authenticated"));
        }
        
        var userOpt = notificationService.getUserByEmail(email);
        if (userOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(ApiResponse.error("Unauthorized", "User not found"));
        }
        
        notificationService.markAllAsRead(userOpt.get().getId());
        return ResponseEntity.ok(ApiResponse.success("All notifications marked as read", "Success"));
    }
    
    /**
     * Delete a notification
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('CUSTOMER', 'ADMIN', 'ADMIN_VEHICLE_OWNER', 'SUPER_ADMIN')")
    @SuppressWarnings("all")
    public ResponseEntity<ApiResponse<String>> deleteNotification(@PathVariable @NonNull Long id,
                                                                  @AuthenticationPrincipal Object principal) {
        // Handle both User object and String (email) as principal
        String email;
        if (principal instanceof User) {
            email = ((User) principal).getEmail();
        } else if (principal instanceof String) {
            email = (String) principal;
        } else {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(ApiResponse.error("Unauthorized", "User not authenticated"));
        }
        
        var userOpt = notificationService.getUserByEmail(email);
        if (userOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(ApiResponse.error("Unauthorized", "User not found"));
        }
        
        Long userId = userOpt.get().getId();
        
        // First verify ownership
        var notificationOpt = notificationService.getNotificationById(id);
        if (notificationOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(ApiResponse.error("Notification not found", "Notification with id " + id + " not found"));
        }
        
        NotificationDTO notification = notificationOpt.get();
        // Check if the notification belongs to the authenticated user
        if (!notification.getUserId().equals(userId)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(ApiResponse.error("Access denied", "You don't have permission to delete this notification"));
        }
        
        if (notificationService.deleteNotification(id)) {
            return ResponseEntity.ok(ApiResponse.success("Notification deleted successfully", "Notification deleted"));
        }
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(ApiResponse.error("Notification not found", "Notification with id " + id + " not found"));
    }
    
    /**
     * Request to become an admin (customer sends request to superadmin)
     */
    @PostMapping("/admin-request")
    @SuppressWarnings("all")
    public ResponseEntity<ApiResponse<NotificationDTO>> requestAdminRole(@AuthenticationPrincipal Object principal,
                                                                        @RequestBody Map<String, String> request) {
        // Handle both User object and String (email) as principal
        String email;
        if (principal instanceof User) {
            email = ((User) principal).getEmail();
        } else if (principal instanceof String) {
            email = (String) principal;
        } else {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(ApiResponse.error("Unauthorized", "User not authenticated. Please login first."));
        }
        
        System.out.println("[DEBUG] Admin request received from: " + email);
        if (email == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(ApiResponse.error("Unauthorized", "User not authenticated. Please login first."));
        }
        
        var userOpt = notificationService.getUserByEmail(email);
        if (userOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(ApiResponse.error("Unauthorized", "User not found in database"));
        }
        
        User user = userOpt.get();
        System.out.println("[DEBUG] User found: " + user.getEmail() + ", role: " + user.getRole());
        
        // Check if user is already an admin
        if (user.getRole() == User.UserRole.ADMIN || user.getRole() == User.UserRole.SUPER_ADMIN) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Request failed", "You are already an admin or superadmin"));
        }
        
        // Check if there's a superadmin to send the request to
        List<User> superAdmins = userRepository.findByRole(User.UserRole.SUPER_ADMIN);
        if (superAdmins.isEmpty()) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Request failed", "No superadmin exists in the system. Please contact support."));
        }
        
        String message = request.get("message");
        
        try {
            Notification notification = adminService.sendAdminRequest(user.getId(), message);
            System.out.println("[DEBUG] Notification created: " + (notification != null ? notification.getId() : "null"));
            if (notification == null) {
                // This shouldn't happen now since we check above
                return ResponseEntity.badRequest()
                        .body(ApiResponse.error("Request failed", "Could not send admin request. Please try again."));
            }
            return ResponseEntity.ok(ApiResponse.success("Admin request sent successfully! The superadmin will review your request.", 
                notificationService.getNotificationById(notification.getId()).orElse(null)));
        } catch (Exception e) {
            System.err.println("[ERROR] Failed to send admin request: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("Error", "Failed to send admin request: " + e.getMessage()));
        }
    }
    
    /**
     * Approve admin request (SuperAdmin only)
     */
    @PostMapping("/{id}/approve-request")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<ApiResponse<String>> approveAdminRequest(@PathVariable @NonNull Long id) {
        try {
            boolean success = adminService.approveAdminRequest(id);
            if (success) {
                return ResponseEntity.ok(ApiResponse.success("Admin request approved", "User has been promoted to admin"));
            }
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Failed", "Could not approve admin request"));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("Error", "Failed to approve admin request: " + e.getMessage()));
        }
    }
    
    /**
     * Decline admin request (SuperAdmin only)
     */
    @PostMapping("/{id}/decline-request")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<ApiResponse<String>> declineAdminRequest(@PathVariable @NonNull Long id) {
        try {
            boolean success = adminService.declineAdminRequest(id);
            if (success) {
                return ResponseEntity.ok(ApiResponse.success("Admin request declined", "Request has been declined"));
            }
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Failed", "Could not decline admin request"));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("Error", "Failed to decline admin request: " + e.getMessage()));
        }
    }
}
