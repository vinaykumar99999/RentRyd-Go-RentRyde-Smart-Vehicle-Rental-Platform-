# Notifications Implementation TODO

## Status: Completed

## Backend Changes

### 1. Update Notification Model
- [x] Add new NotificationType: ADMIN_REQUEST, ADMIN_REQUEST_APPROVED, ADMIN_REQUEST_DECLINED, BOOKING_STATUS_CHANGED
- [x] Add requestStatus field to track admin request status (PENDING, APPROVED, DECLINED)

### 2. Update NotificationDTO
- [x] Add requestStatus field

### 3. Update NotificationService
- [x] Add method to get admin requests for superadmin
- [x] Add getter for NotificationRepository

### 4. Update NotificationRepository
- [x] Add method to find notifications by type

### 5. Update AdminService
- [x] Add booking status change notifications when admin updates booking status
- [x] Add method to approve/decline admin requests

### 6. Update BookingService
- [x] Add notification when booking is approved/declined

### 7. Update NotificationController
- [x] Add endpoints for admin request approval/decline

### 8. Update UserRepository
- [x] Add method to find users by role

## Frontend Changes

### 9. Update api.js
- [x] Add admin request methods

### 10. Update Navbar
- [x] Add notifications link for all authenticated users

### 11. Update schema.sql
- [x] Add new notification types to enum

