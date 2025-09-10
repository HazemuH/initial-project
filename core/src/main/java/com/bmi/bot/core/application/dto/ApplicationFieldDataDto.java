package com.bmi.bot.core.application.dto;

import com.bmi.bot.core.application.entity.ApplicationFieldData.ApprovalLevel;
import com.bmi.bot.core.application.entity.ApplicationFieldData.FieldStatus;
import com.bmi.bot.core.application.entity.ApplicationFieldData.ReviewerRole;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Application Field Data DTO for frontend rendering
 * Contains field value with approval status and complete field configuration
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ApplicationFieldDataDto {
    
    // Field data identification
    private String id;
    private String applicationId;
    private String fieldMasterId;
    
    // Field values (current, original, revised)
    private String fieldValue;
    private String originalValue;
    private String adminRevisedValue;
    
    // Field state
    private Boolean isHidden;
    private Boolean isMandatoryOverride;
    private Boolean isDisabled;
    
    // Approval workflow
    private FieldStatus fieldStatus;
    private ApprovalLevel approvalLevel;
    
    // Validation information
    private String validationErrors; // JSON string with validation error details
    private Boolean validationPassed;
    private LocalDateTime lastValidatedAt;
    
    // Review information
    private String lastReviewedBy;
    private LocalDateTime lastReviewedAt;
    private ReviewerRole reviewerRole;
    private String rejectionReason;
    private String revisionInstructions;
    
    // Admin edit tracking
    private Boolean adminEdited;
    private String adminEditReason;
    
    // Complete field configuration (embedded for frontend convenience)
    private FieldMasterDto fieldMaster;
    
    // Audit fields
    private String createdBy;
    private LocalDateTime createdAt;
    private String updatedBy;
    private LocalDateTime updatedAt;
}
