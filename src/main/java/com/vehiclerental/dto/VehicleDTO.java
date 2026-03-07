package com.vehiclerental.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class VehicleDTO {
    private Long id;
    private String name;
    private String model;
    private String vehicleType;
    private String registrationNumber;
    private BigDecimal dailyRate;
    private String status;
    private String fuelType;
    private String transmission;
    private Integer capacity;
    private Integer mileage;
    private String imageUrl;
    private Long ownerId;
}
