package com.vehiclerental.dto;

import java.util.List;
import java.util.Map;

public class VehicleDeletionResponse {
    private boolean canDelete;
    private String message;
    private int pendingBookings;
    private int confirmedBookings;
    private int activeRentals;
    private int completedBookings;
    private int cancelledBookings;
    private List<Map<String, Object>> bookingDetails;

    public VehicleDeletionResponse() {}

    public VehicleDeletionResponse(boolean canDelete, String message) {
        this.canDelete = canDelete;
        this.message = message;
    }

    public boolean isCanDelete() {
        return canDelete;
    }

    public void setCanDelete(boolean canDelete) {
        this.canDelete = canDelete;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public int getPendingBookings() {
        return pendingBookings;
    }

    public void setPendingBookings(int pendingBookings) {
        this.pendingBookings = pendingBookings;
    }

    public int getConfirmedBookings() {
        return confirmedBookings;
    }

    public void setConfirmedBookings(int confirmedBookings) {
        this.confirmedBookings = confirmedBookings;
    }

    public int getActiveRentals() {
        return activeRentals;
    }

    public void setActiveRentals(int activeRentals) {
        this.activeRentals = activeRentals;
    }

    public int getCompletedBookings() {
        return completedBookings;
    }

    public void setCompletedBookings(int completedBookings) {
        this.completedBookings = completedBookings;
    }

    public int getCancelledBookings() {
        return cancelledBookings;
    }

    public void setCancelledBookings(int cancelledBookings) {
        this.cancelledBookings = cancelledBookings;
    }

    public List<Map<String, Object>> getBookingDetails() {
        return bookingDetails;
    }

    public void setBookingDetails(List<Map<String, Object>> bookingDetails) {
        this.bookingDetails = bookingDetails;
    }
}
