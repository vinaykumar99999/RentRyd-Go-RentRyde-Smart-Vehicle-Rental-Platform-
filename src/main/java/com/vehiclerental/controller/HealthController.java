package com.vehiclerental.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.HashMap;
import java.util.Map;

@RestController
public class HealthController {
    
    @GetMapping("/health")
    public ResponseEntity<Map<String, Object>> health() {
        Map<String, Object> response = new HashMap<>();
        response.put("status", "UP");
        response.put("message", "Vehicle Rental API is running");
        response.put("timestamp", System.currentTimeMillis());
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/")
    public ResponseEntity<Map<String, Object>> root() {
        Map<String, Object> response = new HashMap<>();
        response.put("status", "UP");
        response.put("message", "Vehicle Rental API is running");
        response.put("endpoints", new String[]{
            "/health - Health check",
            "/auth/register - Register user",
            "/auth/login - Login user",
            "/vehicles - Get all vehicles",
            "/bookings - Get user bookings",
            "/admin/stats - Admin statistics"
        });
        return ResponseEntity.ok(response);
    }
}
