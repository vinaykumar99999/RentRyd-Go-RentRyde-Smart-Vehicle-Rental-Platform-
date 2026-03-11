package com.vehiclerental.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "users")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(nullable = false)
    private String password;

    @Column(name = "first_name")
    private String firstName;

    @Column(name = "last_name")
    private String lastName;

    private String phone;

    private String address;

    @Enumerated(EnumType.STRING)
    @Column(columnDefinition = "ENUM('CUSTOMER', 'ADMIN', 'ADMIN_VEHICLE_OWNER', 'SUPER_ADMIN') DEFAULT 'CUSTOMER'")
    private UserRole role = UserRole.CUSTOMER;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    // Required by Spring Security for authentication
    public String getUsername() {
        return email;
    }

    public enum UserRole {
        CUSTOMER, ADMIN, ADMIN_VEHICLE_OWNER, SUPER_ADMIN
    }
}
