package com.bmi.bot.core.application.service.impl;

import com.bmi.bot.core.application.entity.Application;
import com.bmi.bot.core.application.entity.ApplicationFieldData;
import com.bmi.bot.core.application.entity.FieldMaster;
import com.bmi.bot.core.application.repository.ApplicationFieldDataRepository;
import com.bmi.bot.core.application.repository.ApplicationRepository;
import com.bmi.bot.core.application.repository.FieldMasterRepository;
import com.bmi.bot.core.application.service.ApplicationService;
import com.bmi.bot.core.application.service.FieldPolicyResolver;
import com.bmi.bot.core.application.service.SystemParamService;
import com.bmi.common.specification.builder.EntitySpecificationBuilder;
import com.bmi.common.specification.criteria.Criteria;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.Assert;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Implementation of ApplicationService following gateway service patterns
 */
@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class ApplicationServiceImpl implements ApplicationService {

    private final ApplicationRepository applicationRepository;
    private final ApplicationFieldDataRepository applicationFieldDataRepository;
    private final FieldMasterRepository fieldMasterRepository;
    private final EntitySpecificationBuilder<Application> applicationSpecificationBuilder;
    private final FieldPolicyResolver fieldPolicyResolver;
    private final SystemParamService systemParamService;
    private final com.bmi.bot.core.common.client.GatewayUserClient gatewayUserClient;
    private final com.bmi.bot.core.common.client.UtilityEmailClient emailClient;

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    public Page<Application> getApplications(Pageable pageable) {
        Assert.notNull(pageable, "Pageable must not be null");
        log.debug("Getting applications with pagination: {}", pageable);
        return applicationRepository.findAll(pageable);
    }
    
    @Override
    public Page<Application> getApplications(Criteria criteria, Pageable pageable) {
        Assert.notNull(pageable, "Pageable must not be null");
        log.debug("Getting applications with criteria: {} and pagination: {}", criteria, pageable);
        return applicationRepository.findAll(criteria.toSpecification(applicationSpecificationBuilder), pageable);
    }

    @Override
    public Optional<Application> getApplicationById(String id) {
        Assert.hasText(id, "Application ID must not be blank");
        log.debug("Getting application by ID: {}", id);
        return applicationRepository.findById(id);
    }

    @Override
    public Optional<Application> getApplicationByNumber(String applicationNumber) {
        Assert.hasText(applicationNumber, "Application number must not be blank");
        log.debug("Getting application by number: {}", applicationNumber);
        return applicationRepository.findByApplicationNumber(applicationNumber);
    }

    @Override
    public List<Application> getApplicationsByApplicant(String applicantId) {
        Assert.hasText(applicantId, "Applicant ID must not be blank");
        log.debug("Getting applications for applicant: {}", applicantId);
        return applicationRepository.findByApplicantIdOrderByCreatedAtDesc(applicantId);
    }

    @Override
    public List<Application> getReviewQueue(Application.ReviewerRole role) {
        log.debug("Getting review queue for role: {}", role);
        
        if (role == null) {
            // Return all pending applications
            List<Application.ApplicationStatus> pendingStatuses = List.of(
                Application.ApplicationStatus.ADMIN_REVIEW,
                Application.ApplicationStatus.SUPERVISOR_REVIEW
            );
            return applicationRepository.findByStatusInAndCurrentReviewerRoleOrderByPriorityDescCreatedAtAsc(
                pendingStatuses, null);
        }
        
        List<Application.ApplicationStatus> statuses = switch (role) {
            case ADMIN -> List.of(Application.ApplicationStatus.ADMIN_REVIEW);
            case SUPERVISOR -> List.of(Application.ApplicationStatus.SUPERVISOR_REVIEW);
            case MANAGER -> List.of(
                Application.ApplicationStatus.ADMIN_REVIEW,
                Application.ApplicationStatus.SUPERVISOR_REVIEW
            );
        };
        
        return applicationRepository.findByStatusInAndCurrentReviewerRoleOrderByPriorityDescCreatedAtAsc(statuses, role);
    }

    @Override
    public Application createApplication(Application application) {
        Assert.notNull(application, "Application must not be null");
        Assert.notNull(application.getProduct(), "Product must not be null");
        Assert.hasText(application.getApplicantId(), "Applicant ID must not be blank");
        
        log.info("Creating new application for product: {} applicant: {}", 
            application.getProduct().getId(), application.getApplicantId());
        
        // Generate application number
        String applicationNumber = generateApplicationNumber(application.getProduct().getCode());
        application.setApplicationNumber(applicationNumber);
        
        // Set initial status
        application.setStatus(Application.ApplicationStatus.DRAFT);
        application.setReviewLevel(Application.ReviewLevel.NONE);
        
        Application savedApplication = applicationRepository.save(application);
        log.info("Created application with number: {}", applicationNumber);
        
        return savedApplication;
    }

    @Override
    public Application submitApplication(String applicationId) {
        Assert.hasText(applicationId, "Application ID must not be blank");
        
        log.info("Submitting application: {}", applicationId);
        
        Application application = getApplicationById(applicationId)
            .orElseThrow(() -> new IllegalArgumentException("Application not found: " + applicationId));
        
        if (application.getStatus() != Application.ApplicationStatus.DRAFT) {
            throw new IllegalStateException("Application can only be submitted from DRAFT status");
        }
        
        // Update status and timestamps
        application.setStatus(Application.ApplicationStatus.ADMIN_REVIEW);
        application.setReviewLevel(Application.ReviewLevel.ADMIN);
        application.setSubmittedAt(LocalDateTime.now());
        application.setAdminReviewStartedAt(LocalDateTime.now());
        application.setCurrentReviewerRole(Application.ReviewerRole.ADMIN);
        
        return applicationRepository.save(application);
    }

    @Override
    public Application approveApplication(String applicationId, String reviewerId, 
                                        Application.ReviewerRole reviewerRole, String comments) {
        Assert.hasText(applicationId, "Application ID must not be blank");
        Assert.hasText(reviewerId, "Reviewer ID must not be blank");
        Assert.notNull(reviewerRole, "Reviewer role must not be null");
        
        log.info("Approving application: {} by reviewer: {} role: {}", applicationId, reviewerId, reviewerRole);
        
        Application application = getApplicationById(applicationId)
            .orElseThrow(() -> new IllegalArgumentException("Application not found: " + applicationId));
        
        // Determine next step based on current status and reviewer role
        switch (reviewerRole) {
            case ADMIN -> {
                if (application.getStatus() != Application.ApplicationStatus.ADMIN_REVIEW) {
                    throw new IllegalStateException("Invalid status for admin approval");
                }
                boolean requireSupervisor = systemParamService
                    .getActive("system.workflow", "require-supervisor")
                    .map(p -> Boolean.parseBoolean(p.getParamValue()))
                    .orElse(true);

                // Auto-skip L2 when current reviewer has no supervisor
                boolean hasSupervisor = false;
                if (application.getCurrentReviewerId() != null && !application.getCurrentReviewerId().isBlank()) {
                    hasSupervisor = gatewayUserClient.getSupervisorUserId(application.getCurrentReviewerId()).isPresent();
                }

                if (requireSupervisor && hasSupervisor) {
                    // Move to supervisor review
                    application.setStatus(Application.ApplicationStatus.SUPERVISOR_REVIEW);
                    application.setReviewLevel(Application.ReviewLevel.SUPERVISOR);
                    application.setSupervisorReviewStartedAt(LocalDateTime.now());
                    application.setCurrentReviewerRole(Application.ReviewerRole.SUPERVISOR);
                } else {
                    // Final approval (auto-skip L2)
                    application.setStatus(Application.ApplicationStatus.APPROVED);
                    application.setReviewLevel(Application.ReviewLevel.COMPLETED);
                    application.setApprovedAt(LocalDateTime.now());
                    application.setCurrentReviewerId(null);
                    application.setCurrentReviewerRole(null);
                }
            }
            case SUPERVISOR, MANAGER -> {
                if (application.getStatus() != Application.ApplicationStatus.SUPERVISOR_REVIEW) {
                    throw new IllegalStateException("Invalid status for supervisor approval");
                }
                // Final approval
                application.setStatus(Application.ApplicationStatus.APPROVED);
                application.setReviewLevel(Application.ReviewLevel.COMPLETED);
                application.setApprovedAt(LocalDateTime.now());
                application.setCurrentReviewerId(null);
                application.setCurrentReviewerRole(null);
            }
            default -> throw new IllegalArgumentException("Invalid reviewer role for approval: " + reviewerRole);
        }
        
        application.setCurrentReviewerId(reviewerId);
        return applicationRepository.save(application);
    }

    @Override
    public Application rejectApplication(String applicationId, String reviewerId, 
                                       Application.ReviewerRole reviewerRole, String reason) {
        Assert.hasText(applicationId, "Application ID must not be blank");
        Assert.hasText(reviewerId, "Reviewer ID must not be blank");
        Assert.hasText(reason, "Rejection reason must not be blank");
        
        log.info("Rejecting application: {} by reviewer: {}", applicationId, reviewerId);
        
        Application application = getApplicationById(applicationId)
            .orElseThrow(() -> new IllegalArgumentException("Application not found: " + applicationId));
        
        application.setStatus(Application.ApplicationStatus.REJECTED);
        application.setReviewLevel(Application.ReviewLevel.COMPLETED);
        application.setRejectedAt(LocalDateTime.now());
        application.setCurrentReviewerId(reviewerId);
        application.setCurrentReviewerRole(reviewerRole);
        
        return applicationRepository.save(application);
    }

    @Override
    public Application returnForRevision(String applicationId, String reviewerId, 
                                       Application.ReviewerRole reviewerRole, String instructions) {
        Assert.hasText(applicationId, "Application ID must not be blank");
        Assert.hasText(reviewerId, "Reviewer ID must not be blank");
        Assert.hasText(instructions, "Revision instructions must not be blank");
        
        log.info("Returning application for revision: {} by reviewer: {}", applicationId, reviewerId);
        
        Application application = getApplicationById(applicationId)
            .orElseThrow(() -> new IllegalArgumentException("Application not found: " + applicationId));
        
        application.setStatus(Application.ApplicationStatus.CUSTOMER_REVISION);
        application.setCurrentReviewerId(reviewerId);
        application.setCurrentReviewerRole(reviewerRole);

        // Mark all customer revision-required fields to REQUIRES_REVISION and set instructions
        List<ApplicationFieldData> fieldDataList = applicationFieldDataRepository
            .findByApplicationIdOrderByFieldMaster_CustomerDisplayOrder(applicationId);
        for (ApplicationFieldData fd : fieldDataList) {
            if (Boolean.TRUE.equals(fd.getFieldMaster().getCustomerRevisionRequired())) {
                fd.setFieldStatus(ApplicationFieldData.FieldStatus.REQUIRES_REVISION);
                fd.setRevisionInstructions(instructions);
                fd.setLastReviewedBy(reviewerId);
                fd.setLastReviewedAt(LocalDateTime.now());
                fd.setReviewerRole(ApplicationFieldData.ReviewerRole.valueOf(reviewerRole.name()));
                applicationFieldDataRepository.save(fd);
            }
        }

        Application saved = applicationRepository.save(application);

        // Notify customer via email if address available in fields
        String applicantEmail = null;
        for (ApplicationFieldData fd : fieldDataList) {
            if (fd.getFieldMaster() != null
                && fd.getFieldMaster().getFieldName() != null
                && fd.getFieldMaster().getFieldName().equalsIgnoreCase("email")
                && fd.getFieldValue() != null
                && !fd.getFieldValue().isBlank()) {
                applicantEmail = fd.getFieldValue();
                break;
            }
        }
        if (applicantEmail != null) {
            String subject = systemParamService
                .getActive("system.web", "revision-email-subject")
                .map(p -> p.getParamValue())
                .orElse("Revisi Data Pengajuan Anda");
            emailClient.sendEmail(new String[]{applicantEmail}, null, null, subject, "revision-request",
                java.util.Map.of(
                    "applicationNumber", saved.getApplicationNumber(),
                    "instructions", instructions
                )
            );
        }

        return saved;
    }

    @Override
    public List<ApplicationFieldData> getApplicationFields(String applicationId) {
        Assert.hasText(applicationId, "Application ID must not be blank");
        log.debug("Getting field data for application: {}", applicationId);
        return applicationFieldDataRepository.findByApplicationIdOrderByFieldMaster_CustomerDisplayOrder(applicationId);
    }

    @Override
    public ApplicationFieldData saveFieldData(String applicationId, Map<String, Object> fieldData) {
        Assert.hasText(applicationId, "Application ID must not be blank");
        Assert.notNull(fieldData, "Field data must not be null");
        
        String fieldMasterId = (String) fieldData.get("fieldMasterId");
        String fieldValue = (String) fieldData.get("fieldValue");
        
        Assert.hasText(fieldMasterId, "Field master ID must not be blank");
        
        log.debug("Saving field data for application: {} field: {}", applicationId, fieldMasterId);
        
        // Find or create application field data
        ApplicationFieldData appFieldData = applicationFieldDataRepository
            .findByApplicationIdAndFieldMasterId(applicationId, fieldMasterId)
            .orElseGet(() -> {
                Application application = getApplicationById(applicationId)
                    .orElseThrow(() -> new IllegalArgumentException("Application not found: " + applicationId));
                FieldMaster fieldMaster = fieldMasterRepository.findById(fieldMasterId)
                    .orElseThrow(() -> new IllegalArgumentException("Field master not found: " + fieldMasterId));
                
                ApplicationFieldData newData = new ApplicationFieldData();
                newData.setApplication(application);
                newData.setFieldMaster(fieldMaster);
                return newData;
            });

        // Enforce policy for admin update (this endpoint is admin-only)
        String productId = appFieldData.getApplication().getProduct().getId();
        var policies = fieldPolicyResolver.resolvePoliciesByProduct(productId);
        var policy = policies.get(appFieldData.getFieldMaster().getId());
        if (policy != null) {
            if (policy.sensitive()) {
                throw new IllegalStateException("Sensitive field cannot be updated by admin. Use return-for-revision.");
            }
            if (!policy.adminCanRevise()) {
                throw new IllegalStateException("Admin is not allowed to revise this field.");
            }
        }
        
        // Store original value if this is the first time setting
        if (appFieldData.getOriginalValue() == null && fieldValue != null) {
            appFieldData.setOriginalValue(fieldValue);
        }
        
        appFieldData.setFieldValue(fieldValue);
        appFieldData.setFieldStatus(ApplicationFieldData.FieldStatus.PENDING);
        appFieldData.setValidationPassed(false);
        appFieldData.setLastValidatedAt(LocalDateTime.now());
        
        return applicationFieldDataRepository.save(appFieldData);
    }

    @Override
    public void saveCustomerFields(String applicationId, Map<String, Object> fields) {
        Assert.hasText(applicationId, "Application ID must not be blank");
        Assert.notNull(fields, "Fields must not be null");
        // Expect map of fieldMasterId -> value (customer path must NOT enforce admin revise rules)
        fields.forEach((fieldMasterId, value) -> saveCustomerFieldValue(
            applicationId,
            fieldMasterId,
            value != null ? String.valueOf(value) : null
        ));
    }

    /**
     * Save one customer-submitted field value without admin-only revise checks.
     */
    private ApplicationFieldData saveCustomerFieldValue(String applicationId, String fieldMasterId, String fieldValue) {
        Assert.hasText(applicationId, "Application ID must not be blank");
        Assert.hasText(fieldMasterId, "Field master ID must not be blank");

        ApplicationFieldData appFieldData = applicationFieldDataRepository
            .findByApplicationIdAndFieldMasterId(applicationId, fieldMasterId)
            .orElseGet(() -> {
                Application application = getApplicationById(applicationId)
                    .orElseThrow(() -> new IllegalArgumentException("Application not found: " + applicationId));
                FieldMaster fieldMaster = fieldMasterRepository.findById(fieldMasterId)
                    .orElseThrow(() -> new IllegalArgumentException("Field master not found: " + fieldMasterId));
                ApplicationFieldData newData = new ApplicationFieldData();
                newData.setApplication(application);
                newData.setFieldMaster(fieldMaster);
                return newData;
            });

        if (appFieldData.getOriginalValue() == null && fieldValue != null) {
            appFieldData.setOriginalValue(fieldValue);
        }

        appFieldData.setFieldValue(fieldValue);
        appFieldData.setFieldStatus(ApplicationFieldData.FieldStatus.PENDING);
        appFieldData.setValidationPassed(false);
        appFieldData.setLastValidatedAt(LocalDateTime.now());

        return applicationFieldDataRepository.save(appFieldData);
    }

    // removed public reminder/expire; admin/system only if needed

    @Override
    public ApplicationFieldData approveField(String applicationId, String fieldId, String reviewerId, 
                                           ApplicationFieldData.ReviewerRole reviewerRole) {
        Assert.hasText(applicationId, "Application ID must not be blank");
        Assert.hasText(fieldId, "Field ID must not be blank");
        Assert.hasText(reviewerId, "Reviewer ID must not be blank");
        
        log.info("Approving field: {} for application: {} by reviewer: {}", fieldId, applicationId, reviewerId);
        
        ApplicationFieldData fieldData = applicationFieldDataRepository.findById(fieldId)
            .orElseThrow(() -> new IllegalArgumentException("Field data not found: " + fieldId));
        
        fieldData.setFieldStatus(ApplicationFieldData.FieldStatus.APPROVED);
        fieldData.setApprovalLevel( switch (reviewerRole) {
            case ADMIN -> ApplicationFieldData.ApprovalLevel.ADMIN;
            case SUPERVISOR, MANAGER -> ApplicationFieldData.ApprovalLevel.SUPERVISOR;
            default -> throw new IllegalArgumentException("Invalid reviewer role: " + reviewerRole);
        });
        fieldData.setLastReviewedBy(reviewerId);
        fieldData.setLastReviewedAt(LocalDateTime.now());
        fieldData.setReviewerRole(reviewerRole);
        
        return applicationFieldDataRepository.save(fieldData);
    }

    @Override
    public ApplicationFieldData rejectField(String applicationId, String fieldId, String reviewerId, 
                                          ApplicationFieldData.ReviewerRole reviewerRole, String reason) {
        Assert.hasText(applicationId, "Application ID must not be blank");
        Assert.hasText(fieldId, "Field ID must not be blank");
        Assert.hasText(reviewerId, "Reviewer ID must not be blank");
        Assert.hasText(reason, "Rejection reason must not be blank");
        
        log.info("Rejecting field: {} for application: {} by reviewer: {}", fieldId, applicationId, reviewerId);
        
        ApplicationFieldData fieldData = applicationFieldDataRepository.findById(fieldId)
            .orElseThrow(() -> new IllegalArgumentException("Field data not found: " + fieldId));
        
        fieldData.setFieldStatus(ApplicationFieldData.FieldStatus.REJECTED);
        fieldData.setLastReviewedBy(reviewerId);
        fieldData.setLastReviewedAt(LocalDateTime.now());
        fieldData.setReviewerRole(reviewerRole);
        fieldData.setRejectionReason(reason);
        
        return applicationFieldDataRepository.save(fieldData);
    }

    @Override
    public ApplicationFieldData reviseField(String applicationId, String fieldId, String reviewerId, 
                                          String newValue, String reason) {
        Assert.hasText(applicationId, "Application ID must not be blank");
        Assert.hasText(fieldId, "Field ID must not be blank");
        Assert.hasText(reviewerId, "Reviewer ID must not be blank");
        Assert.hasText(newValue, "New value must not be blank");
        Assert.hasText(reason, "Revision reason must not be blank");
        
        log.info("Revising field: {} for application: {} by reviewer: {}", fieldId, applicationId, reviewerId);
        
        ApplicationFieldData fieldData = applicationFieldDataRepository.findById(fieldId)
            .orElseThrow(() -> new IllegalArgumentException("Field data not found: " + fieldId));
        
        // Enforce policy: sensitive fields cannot be revised by admin; admin must return for revision
        String productId = fieldData.getApplication().getProduct().getId();
        var policies = fieldPolicyResolver.resolvePoliciesByProduct(productId);
        var policy = policies.get(fieldData.getFieldMaster().getId());
        if (policy != null) {
            if (policy.sensitive()) {
                throw new IllegalStateException("Sensitive field cannot be revised by admin. Use return-for-revision.");
            }
            if (!policy.adminCanRevise()) {
                throw new IllegalStateException("Admin is not allowed to revise this field: " + fieldId);
            }
        } else if (!fieldData.getFieldMaster().getAdminCanRevise()) {
            // Fallback safeguard to FieldMaster configuration
            throw new IllegalStateException("Field cannot be revised by admin: " + fieldId);
        }
        
        fieldData.setAdminRevisedValue(newValue);
        fieldData.setFieldValue(newValue); // Update current value
        fieldData.setAdminEdited(true);
        fieldData.setAdminEditReason(reason);
        fieldData.setLastReviewedBy(reviewerId);
        fieldData.setLastReviewedAt(LocalDateTime.now());
        fieldData.setFieldStatus(ApplicationFieldData.FieldStatus.APPROVED);
        
        return applicationFieldDataRepository.save(fieldData);
    }

    @Override
    public String generateApplicationNumber(String productCode) {
        Assert.hasText(productCode, "Product code must not be blank");
        
        String timestamp = String.valueOf(System.currentTimeMillis());
        String applicationNumber = productCode + "-" + timestamp.substring(timestamp.length() - 8);
        
        // Ensure uniqueness
        while (existsByApplicationNumber(applicationNumber)) {
            timestamp = String.valueOf(System.currentTimeMillis());
            applicationNumber = productCode + "-" + timestamp.substring(timestamp.length() - 8);
        }
        
        log.debug("Generated application number: {}", applicationNumber);
        return applicationNumber;
    }

    @Override
    public boolean existsByApplicationNumber(String applicationNumber) {
        Assert.hasText(applicationNumber, "Application number must not be blank");
        return applicationRepository.existsByApplicationNumber(applicationNumber);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<ApplicationFieldData> getApplicationFieldData(String applicationId) {
        Assert.hasText(applicationId, "Application ID must not be blank");
        log.debug("Getting field data for application: {}", applicationId);
        return applicationFieldDataRepository.findByApplicationIdOrderByFieldMaster_CustomerDisplayOrder(applicationId);
    }
}
