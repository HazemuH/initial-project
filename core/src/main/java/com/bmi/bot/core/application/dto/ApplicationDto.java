package com.bmi.bot.core.application.dto;

import com.bmi.bot.core.application.entity.Application.ApplicationStatus;
import com.bmi.bot.core.application.entity.Application.Priority;
import com.bmi.bot.core.application.entity.Application.ReviewLevel;
import com.bmi.bot.core.application.entity.Application.ReviewerRole;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Application DTO for frontend rendering
 * Contains full application information with field data
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ApplicationDto {
    
    // Basic application information
    private String id;
    private String productId;
    private String productName;
    private String productCode;
    private String applicationNumber;
    private String applicantId;
    
    // Status and workflow
    private ApplicationStatus status;
    private ReviewLevel reviewLevel;
    private String currentReviewerId;
    private ReviewerRole currentReviewerRole;
    private Priority priority;
    
    // Timeline tracking
    private LocalDateTime submittedAt;
    private LocalDateTime adminReviewStartedAt;
    private LocalDateTime supervisorReviewStartedAt;
    private LocalDateTime approvedAt;
    private LocalDateTime rejectedAt;
    private LocalDateTime slaDeadline;
    
    // Product information
    private ProductDto product;
    
    // All field data for this application
    private List<ApplicationFieldDataDto> fieldData;
    
    // Audit fields
    private String createdBy;
    private LocalDateTime createdAt;
    private String updatedBy;
    private LocalDateTime updatedAt;
}
