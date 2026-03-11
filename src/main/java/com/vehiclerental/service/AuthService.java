package com.vehiclerental.service;

import com.vehiclerental.dto.AuthRequest;
import com.vehiclerental.dto.AuthResponse;
import com.vehiclerental.model.Notification;
import com.vehiclerental.model.User;
import com.vehiclerental.repository.UserRepository;
import com.vehiclerental.security.JwtTokenProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.Optional;
import org.springframework.lang.NonNull;

@Service
public class AuthService {
    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtTokenProvider tokenProvider;

    @Autowired
    private AdminService adminService;

    public AuthResponse register(AuthRequest request) {
        System.out.println("[DEBUG] Registration request received - Email: " + request.getEmail() + ", Role: " + request.getRole());
        
        if (userRepository.findByEmail(request.getEmail()).isPresent()) {
            return AuthResponse.builder()
                    .success(false)
                    .message("User already exists")
                    .build();
        }

        User user = new User();
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setFirstName(request.getFirstName());
        user.setLastName(request.getLastName());
        user.setPhone(request.getPhone());
        user.setAddress(request.getAddress());
        
        // SECURITY FIX: Always default to CUSTOMER role for new registrations
        // Role assignment should only be done by existing admins through admin endpoints
        user.setRole(User.UserRole.CUSTOMER);
        
        user.setCreatedAt(LocalDateTime.now());

        User savedUser = userRepository.save(user);
        
        // If user selected "VEHICLE_OWNER", create an admin request notification
        if (request.getRole() != null && "VEHICLE_OWNER".equalsIgnoreCase(request.getRole())) {
            // Create admin request notification for the superadmin
            String requestMessage = String.format("User %s (%s %s) has requested to become a Vehicle Owner. Phone: %s",
                savedUser.getEmail(),
                savedUser.getFirstName() != null ? savedUser.getFirstName() : "",
                savedUser.getLastName() != null ? savedUser.getLastName() : "",
                savedUser.getPhone() != null ? savedUser.getPhone() : "Not provided");
            
            System.out.println("[DEBUG] Role selected is VEHICLE_OWNER, creating admin request for: " + savedUser.getEmail());
            System.out.println("[DEBUG] Request message: " + requestMessage);
            
            try {
                Notification adminRequest = adminService.sendAdminRequest(savedUser.getId(), requestMessage);
                if (adminRequest != null) {
                    System.out.println("[INFO] Admin request created successfully for user: " + savedUser.getEmail() + ", notification ID: " + adminRequest.getId());
                } else {
                    System.out.println("[WARNING] Admin request returned null for user: " + savedUser.getEmail());
                }
            } catch (Exception e) {
                System.err.println("[ERROR] Failed to create admin request: " + e.getMessage());
                e.printStackTrace();
                // User is still created with CUSTOMER role, but admin request failed
            }
        } else {
            System.out.println("[DEBUG] Role selected is: " + request.getRole());
        }
        
        String token = tokenProvider.generateToken(savedUser.getEmail(), savedUser.getRole().toString());

        return AuthResponse.fromUser(savedUser, token);
    }

    public AuthResponse login(AuthRequest request) {
        Optional<User> userOptional = userRepository.findByEmail(request.getEmail());

        if (userOptional.isEmpty()) {
            return AuthResponse.builder()
                    .success(false)
                    .message("User not found")
                    .build();
        }

        User user = userOptional.get();
        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            return AuthResponse.builder()
                    .success(false)
                    .message("Invalid password")
                    .build();
        }

        String token = tokenProvider.generateToken(user.getEmail(), user.getRole().toString());
        return AuthResponse.fromUser(user, token);
    }

    public Optional<User> getUserByEmail(String email) {
        return userRepository.findByEmail(email);
    }

    public Optional<User> getUserById(@NonNull Long id) {
        return userRepository.findById(id);
    }
}
