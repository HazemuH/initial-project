package com.bmi.bot.core.application.dto;

import com.bmi.bot.core.application.entity.MasterDataSource.EndpointMethod;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Master Data Source DTO for frontend rendering
 * Contains all master data source information for dropdowns/selections
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MasterDataSourceDto {
    
    private String id;
    private String sourceName;
    private String sourceDescription;
    private String endpointUrl;
    private EndpointMethod endpointMethod;
    private String requestConfig; // JSON string for request configuration
    private String responseMapping; // JSON string for response field mapping
    private Boolean cacheEnabled;
    private Integer cacheDurationMinutes;
    private String fallbackData; // JSON string for fallback options
    private Boolean isActive;
    private LocalDateTime lastSyncAt;
    private String lastSyncStatus;
    
    // Audit fields
    private String createdBy;
    private LocalDateTime createdAt;
    private String updatedBy;
    private LocalDateTime updatedAt;
}
