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

import java.time.LocalDateTime;

/**
 * Application entity for BOT loan/card applications
 * Manages the lifecycle of customer applications with approval workflow
 */
@Entity
@Table(name = "applications")
@Getter
@Setter
public class Application extends BaseEntity {
    
    @Id
    @GeneratedValue(generator = "uuid2")
    @UuidGenerator
    @Column(name = "id", length = 64)
    private String id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;
    
    @Column(name = "application_number", nullable = false, unique = true, length = 50)
    private String applicationNumber; // Auto-generated unique number
    
    @Column(name = "applicant_id", nullable = false, length = 64)
    private String applicantId; // Reference to customer/user
    
    // Status & Workflow
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private ApplicationStatus status = ApplicationStatus.DRAFT;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "review_level", nullable = false)
    private ReviewLevel reviewLevel = ReviewLevel.NONE;
    
    @Column(name = "current_reviewer_id", length = 64)
    private String currentReviewerId;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "current_reviewer_role")
    private ReviewerRole currentReviewerRole;
    
    // Workflow Timestamps
    @Column(name = "submitted_at")
    private LocalDateTime submittedAt;
    
    @Column(name = "admin_review_started_at")
    private LocalDateTime adminReviewStartedAt;
    
    @Column(name = "supervisor_review_started_at")
    private LocalDateTime supervisorReviewStartedAt;
    
    @Column(name = "approved_at")
    private LocalDateTime approvedAt;
    
    @Column(name = "rejected_at")
    private LocalDateTime rejectedAt;
    
    // Metadata
    @Enumerated(EnumType.STRING)
    @Column(name = "priority", nullable = false)
    private Priority priority = Priority.NORMAL;
    
    @Column(name = "sla_deadline")
    private LocalDateTime slaDeadline;
    
    public enum ApplicationStatus {
        DRAFT, SUBMITTED, ADMIN_REVIEW, SUPERVISOR_REVIEW, CUSTOMER_REVISION, APPROVED, REJECTED, WITHDRAWN
    }
    
    public enum ReviewLevel {
        NONE, ADMIN, SUPERVISOR, COMPLETED
    }
    
    public enum ReviewerRole {
        ADMIN, SUPERVISOR, MANAGER
    }
    
    public enum Priority {
        LOW, NORMAL, HIGH, URGENT
    }
}
