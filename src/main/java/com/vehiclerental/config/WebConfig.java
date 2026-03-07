package com.vehiclerental.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.lang.NonNull;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.io.File;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Value("${app.upload.dir:./uploads}")
    private String uploadDir;

    @Override
    public void addResourceHandlers(@NonNull ResourceHandlerRegistry registry) {
        // Convert relative path to absolute path
        String absolutePath = new File(uploadDir).getAbsolutePath();
        // Add resource handler for uploaded files
        registry.addResourceHandler("/uploads/**")
                .addResourceLocations("file:////" + absolutePath.replace("\\", "/") + "/");
    }
}
