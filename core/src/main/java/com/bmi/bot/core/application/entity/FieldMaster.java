package com.bmi.bot.core.application.entity;

import com.bmi.common.base.entity.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.UuidGenerator;

/**
 * Field Master entity for dynamic form configuration
 * Defines fields for different product applications with step mapping
 */
@Entity
@Table(name = "field_masters")
@Getter
@Setter
public class FieldMaster extends BaseEntity {
    
    @Id
    @GeneratedValue(generator = "uuid2")
    @UuidGenerator
    @Column(name = "id", length = 64)
    private String id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;
    
    @Column(name = "field_name", nullable = false, length = 128)
    private String fieldName; // 'full_name', 'loan_amount', 'ktp_photo'
    
    @Enumerated(EnumType.STRING)
    @Column(name = "field_type", nullable = false)
    private FieldType fieldType;
    
    @Column(name = "field_category", length = 64)
    private String fieldCategory; // 'personal', 'financial', 'documents', 'employment'
    
    @Column(name = "description", columnDefinition = "TEXT")
    private String description;
    
    // Mandatory Configuration
    @Column(name = "is_mandatory", nullable = false)
    private Boolean isMandatory = false;
    
    @Column(name = "conditional_mandatory", columnDefinition = "JSONB")
    private String conditionalMandatory;
    /*
    Example conditional_mandatory:
    {
      "conditions": [
        {
          "when_field": "employment_type",
          "equals": "EMPLOYED",
          "then_mandatory": true
        }
      ]
    }
    */
    
    // Master Data Source (for dropdowns)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "master_data_source_id")
    private MasterDataSource masterDataSource;
    
    @Column(name = "master_data_params", columnDefinition = "JSONB")
    private String masterDataParams;
    /*
    Example master_data_params:
    {
      "product_type": "PL",
      "category": "LOAN_PURPOSE",
      "filters": {"employment_type": "${employment_type}"}
    }
    */
    
    // Customer Interface Configuration
    @Column(name = "customer_step_number")
    private Integer customerStepNumber; // 1, 2, 3, etc.
    
    @Column(name = "customer_display_order")
    private Integer customerDisplayOrder;
    
    @Column(name = "customer_section", length = 64)
    private String customerSection; // 'personal_info', 'documents'
    
    @Column(name = "customer_visible", nullable = false)
    private Boolean customerVisible = true;
    
    // Admin Interface Configuration
    @Column(name = "admin_step_number")
    private Integer adminStepNumber; // Different from customer step
    
    @Column(name = "admin_display_order")
    private Integer adminDisplayOrder;
    
    @Column(name = "admin_section", length = 64)
    private String adminSection; // 'verification', 'review'
    
    @Column(name = "admin_visible", nullable = false)
    private Boolean adminVisible = true;
    
    // BOT Admin Configuration
    @Column(name = "admin_can_revise", nullable = false)
    private Boolean adminCanRevise = false; // Can admin directly edit?
    
    @Column(name = "customer_revision_required", nullable = false)
    private Boolean customerRevisionRequired = true; // Must customer revise if rejected?
    
    // Security
    @Column(name = "is_sensitive_data", nullable = false)
    private Boolean isSensitiveData = false;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "sensitivity_level", nullable = false)
    private SensitivityLevel sensitivityLevel = SensitivityLevel.INTERNAL;
    
    // Field Configuration (Framework Agnostic)
    @Column(name = "field_config", columnDefinition = "JSONB")
    private String fieldConfig;
    /*
    Example field_config:
    {
      "input": {
        "type": "text",
        "placeholder": "Enter your full name",
        "maxLength": 255,
        "minLength": 3,
        "pattern": "^[a-zA-Z\\s\\.]+$"
      },
      "validation": {
        "required": true,
        "min": 5000000,
        "max": 500000000
      },
      "display": {
        "label": "Full Name",
        "help_text": "Enter name as per ID card",
        "prefix": "Rp",
        "format": "currency"
      },
      "behavior": {
        "clearable": true,
        "searchable": false
      },
      "file": {
        "accept": "image/*,.pdf",
        "max_size_mb": 5,
        "max_files": 1
      },
      "admin": {
        "readonly": true,
        "show_verification_controls": true,
        "show_approval_buttons": true
      }
    }
    */
    
    // Dependencies
    @Column(name = "dependency_rules", columnDefinition = "JSONB")
    private String dependencyRules;
    /*
    Example dependency_rules:
    {
      "show_when": {
        "field": "employment_type",
        "operator": "IN",
        "values": ["EMPLOYED", "CONTRACT"]
      },
      "hide_when": {
        "field": "loan_purpose",
        "operator": "EQUALS",
        "value": "PERSONAL"
      }
    }
    */
    
    public enum FieldType {
        TEXT, NUMBER, EMAIL, PHONE, DATE, DROPDOWN, SELECT, CHECKBOX, RADIO, TEXTAREA, FILE, CURRENCY, PERCENTAGE
    }
    
    public enum SensitivityLevel {
        PUBLIC, INTERNAL, CONFIDENTIAL, RESTRICTED
    }
}
