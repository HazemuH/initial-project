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
import jakarta.persistence.UniqueConstraint;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.annotations.UuidGenerator;
import org.hibernate.type.SqlTypes;

import java.time.LocalDateTime;

/**
 * Application Field Data entity
 * Stores actual field values for each application with approval tracking
 */
@Entity
@Table(name = "application_field_data", 
       uniqueConstraints = @UniqueConstraint(columnNames = {"application_id", "field_master_id"}))
@Getter
@Setter
public class ApplicationFieldData extends BaseEntity {
    
    @Id
    @GeneratedValue(generator = "uuid2")
    @UuidGenerator
    @Column(name = "id", length = 64)
    private String id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "application_id", nullable = false)
    private Application application;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "field_master_id", nullable = false)
    private FieldMaster fieldMaster;
    
    // Values
    @Column(name = "field_value", columnDefinition = "TEXT")
    private String fieldValue; // Current value
    
    @Column(name = "original_value", columnDefinition = "TEXT")
    private String originalValue; // Original customer value
    
    @Column(name = "admin_revised_value", columnDefinition = "TEXT")
    private String adminRevisedValue; // Admin edited value
    
    // Dynamic State (based on dependencies)
    @Column(name = "is_hidden", nullable = false)
    private Boolean isHidden = false;
    
    @Column(name = "is_mandatory_override", nullable = false)
    private Boolean isMandatoryOverride = false;
    
    @Column(name = "is_disabled", nullable = false)
    private Boolean isDisabled = false;
    
    // Status & Approval
    @Enumerated(EnumType.STRING)
    @Column(name = "field_status", nullable = false)
    private FieldStatus fieldStatus = FieldStatus.PENDING;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "approval_level", nullable = false)
    private ApprovalLevel approvalLevel = ApprovalLevel.NONE;
    
    // Validation
    @Column(name = "validation_errors")
    @JdbcTypeCode(SqlTypes.JSON)
    private Object validationErrors;
    /*
    Example validation_errors:
    [
      {"field": "minLength", "message": "Name must be at least 3 characters"},
      {"field": "pattern", "message": "Invalid format"}
    ]
    */
    
    @Column(name = "validation_passed", nullable = false)
    private Boolean validationPassed = false;
    
    @Column(name = "last_validated_at")
    private LocalDateTime lastValidatedAt;
    
    // Review Tracking
    @Column(name = "last_reviewed_by", length = 64)
    private String lastReviewedBy;
    
    @Column(name = "last_reviewed_at")
    private LocalDateTime lastReviewedAt;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "reviewer_role")
    private ReviewerRole reviewerRole;
    
    @Column(name = "rejection_reason", columnDefinition = "TEXT")
    private String rejectionReason;
    
    @Column(name = "revision_instructions", columnDefinition = "TEXT")
    private String revisionInstructions;
    
    // Admin Editing
    @Column(name = "admin_edited", nullable = false)
    private Boolean adminEdited = false;
    
    @Column(name = "admin_edit_reason", columnDefinition = "TEXT")
    private String adminEditReason;
    
    public enum FieldStatus {
        PENDING, VALID, INVALID, APPROVED, REJECTED, REQUIRES_REVISION, CUSTOMER_REVISION_PENDING
    }
    
    public enum ApprovalLevel {
        NONE, ADMIN, SUPERVISOR
    }
    
    public enum ReviewerRole {
        ADMIN, SUPERVISOR, MANAGER
    }
}
