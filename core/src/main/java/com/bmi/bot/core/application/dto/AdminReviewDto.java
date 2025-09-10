package com.bmi.bot.core.application.dto;

import com.bmi.bot.core.application.entity.Application.ApplicationStatus;
import com.bmi.bot.core.application.entity.Application.Priority;
import com.bmi.bot.core.application.entity.Application.ReviewLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * Admin Review DTO - Optimized for admin review interface
 * Contains complete application data with admin-specific controls
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AdminReviewDto {
    
    // Application overview
    private String applicationId;
    private String applicationNumber;
    private String productName;
    private String applicantId;
    private ApplicationStatus status;
    private ReviewLevel reviewLevel;
    private Priority priority;
    
    // Timeline
    private LocalDateTime submittedAt;
    private LocalDateTime adminReviewStartedAt;
    private LocalDateTime slaDeadline;
    private Boolean isOverdue;
    
    // Current reviewer info
    private String currentReviewerId;
    private Boolean isCurrentReviewer;
    
    // Admin view organized by steps/sections
    private Map<Integer, AdminStepDto> steps;
    
    // Review actions available
    private List<String> availableActions; // APPROVE, REJECT, REQUEST_REVISION, etc.
    private Boolean canEdit;
    private Boolean canApprove;
    private Boolean canReject;
    
    /**
     * Admin Step DTO - One step in admin review
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class AdminStepDto {
        private Integer stepNumber;
        private String stepTitle;
        private Map<String, List<AdminFieldDto>> sections;
        private Boolean hasIssues;
        private Integer totalFields;
        private Integer approvedFields;
        private Integer rejectedFields;
    }
    
    /**
     * Admin Field DTO - Field for admin review with full control
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class AdminFieldDto {
        // Field identification
        private String fieldId;
        private String fieldName;
        private String fieldType;
        private String label;
        private String description;
        
        // Values (customer, original, admin-revised)
        private String customerValue;
        private String originalValue;
        private String adminRevisedValue;
        private String currentValue; // The value currently being used
        
        // Field permissions
        private Boolean canRevise;
        private Boolean canApprove;
        private Boolean canReject;
        private Boolean canRequestRevision;
        
        // Current status
        private String fieldStatus;
        private String approvalLevel;
        private Boolean hasValidationErrors;
        private List<String> validationErrors;
        
        // Review history
        private String lastReviewedBy;
        private LocalDateTime lastReviewedAt;
        private String rejectionReason;
        private String revisionInstructions;
        
        // Security
        private Boolean isSensitiveData;
        private String sensitivityLevel;
        private Boolean shouldMask; // For display purposes
        
        // Admin UI configuration
        private String adminUiConfig; // JSON for admin-specific controls
        private Integer displayOrder;
        
        // Master data (if applicable)
        private List<CustomerFormDto.OptionDto> options;
        
        // Edit tracking
        private Boolean adminEdited;
        private String adminEditReason;
        private LocalDateTime adminEditedAt;
    }
}
