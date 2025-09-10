package com.bmi.bot.core.application.service;

import com.bmi.bot.core.application.entity.Application;
import com.bmi.bot.core.application.entity.ApplicationFieldData;
import com.bmi.common.specification.criteria.Criteria;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Service interface for Application management
 */
public interface ApplicationService {
    
    /**
     * Get applications with pagination
     */
    Page<Application> getApplications(Pageable pageable);
    
    /**
     * Get applications with criteria-based filtering and pagination
     */
    Page<Application> getApplications(Criteria criteria, Pageable pageable);
    
    /**
     * Get application by ID
     */
    Optional<Application> getApplicationById(String id);
    
    /**
     * Get application by application number
     */
    Optional<Application> getApplicationByNumber(String applicationNumber);
    
    /**
     * Get applications by applicant
     */
    List<Application> getApplicationsByApplicant(String applicantId);
    
    /**
     * Get applications in review queue
     */
    List<Application> getReviewQueue(Application.ReviewerRole role);
    
    /**
     * Create new application
     */
    Application createApplication(Application application);
    
    /**
     * Submit application for review
     */
    Application submitApplication(String applicationId);
    
    /**
     * Approve application
     */
    Application approveApplication(String applicationId, String reviewerId, Application.ReviewerRole reviewerRole, String comments);
    
    /**
     * Reject application
     */
    Application rejectApplication(String applicationId, String reviewerId, Application.ReviewerRole reviewerRole, String reason);
    
    /**
     * Return application for customer revision
     */
    Application returnForRevision(String applicationId, String reviewerId, Application.ReviewerRole reviewerRole, String instructions);
    
    /**
     * Get all field data for application
     */
    List<ApplicationFieldData> getApplicationFields(String applicationId);
    
    /**
     * Save field data for application
     */
    ApplicationFieldData saveFieldData(String applicationId, Map<String, Object> fieldData);
    
    /**
     * Approve specific field
     */
    ApplicationFieldData approveField(String applicationId, String fieldId, String reviewerId, ApplicationFieldData.ReviewerRole reviewerRole);
    
    /**
     * Reject specific field
     */
    ApplicationFieldData rejectField(String applicationId, String fieldId, String reviewerId, ApplicationFieldData.ReviewerRole reviewerRole, String reason);
    
    /**
     * Admin revise field value
     */
    ApplicationFieldData reviseField(String applicationId, String fieldId, String reviewerId, String newValue, String reason);
    
    /**
     * Generate application number
     */
    String generateApplicationNumber(String productCode);
    
    /**
     * Check if application number exists
     */
    boolean existsByApplicationNumber(String applicationNumber);
    
    /**
     * Get all field data for application
     */
    List<ApplicationFieldData> getApplicationFieldData(String applicationId);

    /**
     * Save customer-submitted field values in bulk
     */
    void saveCustomerFields(String applicationId, Map<String, Object> fields);

    /**
     * Send a reminder to customer for pending revision
     */
    // removed public reminder/expire; admin/system only if needed
}
