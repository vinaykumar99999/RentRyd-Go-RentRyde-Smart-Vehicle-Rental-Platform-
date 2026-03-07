package com.vehiclerental.controller;

import com.vehiclerental.dto.ApiResponse;
import com.vehiclerental.model.Vehicle;
import com.vehiclerental.repository.VehicleRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/upload")
public class UploadController {

    @Value("${app.upload.dir:./uploads}")
    private String uploadDir;

    @Value("${app.api.url:http://localhost:8080}")
    private String apiUrl;

    @Autowired
    private VehicleRepository vehicleRepository;

    @PostMapping("/image")
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN')")
    public ResponseEntity<ApiResponse<String>> uploadImage(@RequestParam("file") MultipartFile file) {
        if (file.isEmpty()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error("Invalid file", "Please select a file to upload"));
        }

        try {
            // Create upload directory if it doesn't exist
            Path uploadPath = Paths.get(uploadDir);
            if (!Files.exists(uploadPath)) {
                Files.createDirectories(uploadPath);
            }

            // Get file extension
            String originalFilename = file.getOriginalFilename();
            String extension = "";
            if (originalFilename != null && originalFilename.contains(".")) {
                extension = originalFilename.substring(originalFilename.lastIndexOf("."));
            }

            // Generate unique filename
            String filename = UUID.randomUUID().toString() + extension;

            // Save file
            Path filePath = uploadPath.resolve(filename);
            Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);

            // Return the URL
            String imageUrl = "/uploads/" + filename;
            return ResponseEntity.ok(ApiResponse.success("Image uploaded successfully", imageUrl));

        } catch (IOException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("Upload failed", e.getMessage()));
        }
    }

    @DeleteMapping("/image")
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN')")
    public ResponseEntity<ApiResponse<String>> deleteImage(@RequestParam("filename") String filename) {
        try {
            Path filePath = Paths.get(uploadDir, filename);
            if (Files.exists(filePath)) {
                Files.delete(filePath);
                return ResponseEntity.ok(ApiResponse.success("Image deleted successfully", filename));
            }
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(ApiResponse.error("File not found", "Image not found: " + filename));
        } catch (IOException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("Delete failed", e.getMessage()));
        }
    }

    @PostMapping("/migrate-images")
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN')")
    public ResponseEntity<ApiResponse<Map<String, Integer>>> migrateImageUrls() {
        try {
            List<Vehicle> vehicles = vehicleRepository.findAll();
            int updatedCount = 0;
            int skippedCount = 0;

            for (Vehicle vehicle : vehicles) {
                String imageUrl = vehicle.getImageUrl();
                if (imageUrl != null && !imageUrl.isEmpty()) {
                    // Check if URL is a relative path starting with /uploads/
                    if (imageUrl.startsWith("/uploads/")) {
                        // Convert to full URL
                        String fullUrl = apiUrl + imageUrl;
                        vehicle.setImageUrl(fullUrl);
                        vehicleRepository.save(vehicle);
                        updatedCount++;
                    } else if (!imageUrl.startsWith("http://") && !imageUrl.startsWith("https://")) {
                        // Handle other relative paths
                        String fullUrl = apiUrl + "/" + imageUrl;
                        vehicle.setImageUrl(fullUrl);
                        vehicleRepository.save(vehicle);
                        updatedCount++;
                    } else {
                        // Already has full URL
                        skippedCount++;
                    }
                } else {
                    skippedCount++;
                }
            }

            Map<String, Integer> result = new HashMap<>();
            result.put("updatedCount", updatedCount);
            result.put("skippedCount", skippedCount);

            return ResponseEntity.ok(ApiResponse.success("Image URLs migrated successfully", result));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("Migration failed", e.getMessage()));
        }
    }
}
