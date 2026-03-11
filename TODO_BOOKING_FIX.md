# MyBookings Fix Plan

## Issues Fixed:
1. Admin bookings query required vehicles to have an owner - FIXED by adding new query methods that include vehicles without owners
2. No sample bookings in database - FIXED by adding sample bookings in DataInitializer

## Files Edited:
1. `src/main/java/com/vehiclerental/repository/BookingRepository.java` - Added new query methods
2. `src/main/java/com/vehiclerental/service/BookingService.java` - Added service methods
3. `src/main/java/com/vehiclerental/controller/BookingController.java` - Updated endpoints
4. `src/main/java/com/vehiclerental/service/AdminService.java` - Updated to use new methods
5. `src/main/java/com/vehiclerental/repository/PaymentRepository.java` - Added new query methods
6. `src/main/java/com/vehiclerental/config/DataInitializer.java` - Added sample bookings

## Steps Completed:
- [x] 1. Add new repository method to find bookings for admin including vehicles without owners
- [x] 2. Add new service method to get bookings by owner including null owner vehicles
- [x] 3. Update controller to use the new service method
- [x] 4. Update AdminService to use new methods
- [x] 5. Update PaymentRepository for payment queries
- [x] 6. Add sample bookings to DataInitializer
- [x] 7. Build verification - SUCCESS

## Summary of Changes:
- Added `findByVehicleOwnerIdIncludingNull()` and `findPendingBookingsByVehicleOwnerIdIncludingNull()` to BookingRepository
- Added corresponding service methods in BookingService
- Updated BookingController endpoints to use the new methods
- Added `findByVehicleOwnerIdIncludingNull()` to PaymentRepository
- Added sample bookings creation in DataInitializer for testing

## To Test:
1. Restart the application to create sample bookings
