package com.bmi.bot.core.application.dto;

import com.bmi.bot.core.application.entity.FieldMaster.FieldType;
import com.bmi.bot.core.application.entity.FieldMaster.SensitivityLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Field Master DTO for frontend rendering
 * Contains comprehensive field configuration for dynamic form generation
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FieldMasterDto {
    
    // Basic field information
    private String id;
    private String productId;
    private String productName;
    private String productCode;
    private String fieldName;
    private FieldType fieldType;
    private String fieldCategory;
    private String description;
    
    // Validation rules
    private Boolean isMandatory;
    private String conditionalMandatory; // JSON string for complex conditional rules
    
    // Master data configuration
    private String masterDataSourceId;
    private String masterDataSourceName;
    private String masterDataParams; // JSON string for dynamic parameters
    
    // Customer view configuration
    private Integer customerStepNumber;
    private Integer customerDisplayOrder;
    private String customerSection;
    private Boolean customerVisible;
    
    // Admin view configuration  
    private Integer adminStepNumber;
    private Integer adminDisplayOrder;
    private String adminSection;
    private Boolean adminVisible;
    private Boolean adminCanRevise;
    private Boolean customerRevisionRequired;
    
    // Security configuration
    private Boolean isSensitiveData;
    private SensitivityLevel sensitivityLevel;
    
    // Field configuration (JSON for framework-agnostic UI config)
    private String fieldConfig; // Contains validators, UI hints, etc.
    private String dependencyRules; // JSON for show/hide logic
    
    // Master data source details (for dropdown rendering)
    private MasterDataSourceDto masterDataSource;
    
    // Audit fields
    private String createdBy;
    private LocalDateTime createdAt;
    private String updatedBy;
    private LocalDateTime updatedAt;
}
