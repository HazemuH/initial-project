package com.bmi.bot.core.application.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Product DTO for frontend rendering
 * Contains all product information needed by UI
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProductDto {
    
    private String id;
    private String name;
    private String code;
    private String description;
    private String category;
    private Boolean isActive;
    private String configuration; // JSON string for flexible product-specific config
    
    // Audit fields
    private String createdBy;
    private LocalDateTime createdAt;
    private String updatedBy;
    private LocalDateTime updatedAt;
}
