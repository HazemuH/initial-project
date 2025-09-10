package com.bmi.bot.core.application.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

/**
 * Customer Form DTO - Optimized for customer-facing form rendering
 * Contains organized field data by steps/sections for customer view
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CustomerFormDto {
    
    // Application basic info
    private String applicationId;
    private String applicationNumber;
    private String productName;
    private String productCode;
    
    // Form structure organized by steps
    private Map<Integer, CustomerStepDto> steps;
    
    // Current application status
    private String status;
    private Boolean canEdit;
    private Boolean requiresRevision;
    private List<String> revisionInstructions;
    
    /**
     * Customer Step DTO - Represents one step in customer form
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CustomerStepDto {
        private Integer stepNumber;
        private String stepTitle;
        private String stepDescription;
        private Map<String, List<CustomerFieldDto>> sections; // section -> fields
        private Boolean completed;
        private Boolean hasErrors;
    }
    
    /**
     * Customer Field DTO - Field configuration for customer view
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CustomerFieldDto {
        // Field identification
        private String fieldId;
        private String fieldName;
        private String fieldType;
        private String label;
        private String description;
        private String placeholder;
        
        // Current value
        private String value;
        private Boolean isRequired;
        private Boolean isDisabled;
        private Boolean isHidden;
        
        // Validation
        private String validationRules; // JSON string
        private List<String> validationErrors;
        private Boolean hasError;
        
        // UI Configuration
        private String uiConfig; // JSON for frontend-specific rendering
        private Integer displayOrder;
        
        // Master data (for dropdowns)
        private List<OptionDto> options;
        private String masterDataEndpoint;
        
        // Dependencies
        private String dependencyRules; // JSON for show/hide logic
        
        // Revision information
        private Boolean requiresRevision;
        private String revisionReason;
    }
    
    /**
     * Option DTO for dropdown/select fields
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class OptionDto {
        private String value;
        private String label;
        private String description;
        private Boolean isDefault;
        private Boolean isDisabled;
    }
}
