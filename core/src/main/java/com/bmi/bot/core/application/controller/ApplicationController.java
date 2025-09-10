package com.bmi.bot.core.application.controller;

import com.bmi.bot.core.application.dto.AdminReviewDto;
import com.bmi.bot.core.application.dto.ApplicationDto;
import com.bmi.bot.core.application.dto.CustomerFormDto;
import com.bmi.bot.core.application.entity.Application;
import com.bmi.bot.core.application.entity.ApplicationFieldData;
import com.bmi.bot.core.application.mapper.ApplicationMapper;
import com.bmi.bot.core.application.service.ApplicationService;
import com.bmi.common.specification.annotation.CriteriaParam;
import com.bmi.common.specification.criteria.Criteria;
import com.bmi.common.web.service.ResponseService;
import com.bmi.common.web.wrapper.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/**
 * REST Controller for Application management
 * Manages BOT loan/card applications with field-level approval workflow
 * Following gateway controller patterns
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/applications")
@RequiredArgsConstructor
@Tag(name = "Application Management", description = "APIs for managing BOT loan/card applications")
public class ApplicationController {
    
    private final ApplicationService applicationService;
    private final ResponseService responseService;
    private final ApplicationMapper applicationMapper;
    
    @GetMapping
    @Operation(summary = "Get all applications with pagination and filtering")
    @PreAuthorize("hasPermission('APPLICATION', 'READ')")
    public ResponseEntity<ApiResponse<Page<Application>>> getAllApplications(@CriteriaParam Criteria criteria, Pageable pageable) {
        log.info("Getting applications with criteria: {} and pagination: {}", criteria, pageable);
        Page<Application> applications = applicationService.getApplications(criteria, pageable);
        return responseService.toResponse(responseService.success(applications, "Applications retrieved successfully"));
    }
    
    @GetMapping("/{id}")
    @Operation(summary = "Get application by ID")
    @PreAuthorize("hasPermission('APPLICATION', 'READ')")
    public ResponseEntity<ApiResponse<Application>> getApplicationById(@PathVariable String id) {
        log.info("Getting application by ID: {}", id);
        Application application = applicationService.getApplicationById(id)
            .orElseThrow(() -> new IllegalArgumentException("Application not found: " + id));
        return responseService.toResponse(responseService.success(application, "Application retrieved successfully"));
    }
    
    @GetMapping("/number/{applicationNumber}")
    @Operation(summary = "Get application by application number")
    @PreAuthorize("hasPermission('APPLICATION', 'READ')")
    public ResponseEntity<ApiResponse<Application>> getApplicationByNumber(@PathVariable String applicationNumber) {
        log.info("Getting application by number: {}", applicationNumber);
        Application application = applicationService.getApplicationByNumber(applicationNumber)
            .orElseThrow(() -> new IllegalArgumentException("Application not found: " + applicationNumber));
        return responseService.toResponse(responseService.success(application, "Application retrieved successfully"));
    }
    
    @GetMapping("/applicant/{applicantId}")
    @Operation(summary = "Get applications by applicant")
    @PreAuthorize("hasPermission('APPLICATION', 'READ')")
    public ResponseEntity<ApiResponse<List<Application>>> getApplicationsByApplicant(@PathVariable String applicantId) {
        log.info("Getting applications for applicant: {}", applicantId);
        List<Application> applications = applicationService.getApplicationsByApplicant(applicantId);
        return responseService.toResponse(responseService.success(applications, "Applications retrieved successfully"));
    }
    
    @GetMapping("/review/queue")
    @Operation(summary = "Get applications in review queue")
    @PreAuthorize("hasPermission('APPLICATION', 'READ')")
    public ResponseEntity<ApiResponse<List<Application>>> getReviewQueue(
            @RequestParam(required = false) Application.ReviewerRole role) {
        log.info("Getting review queue for role: {}", role);
        List<Application> applications = applicationService.getReviewQueue(role);
        return responseService.toResponse(responseService.success(applications, "Review queue retrieved successfully"));
    }
    
    @PostMapping
    @Operation(summary = "Create new application")
    @PreAuthorize("hasPermission('APPLICATION', 'CREATE')")
    public ResponseEntity<ApiResponse<Application>> createApplication(@Valid @RequestBody Application application) {
        log.info("Creating new application for product: {}", application.getProduct().getId());
        Application createdApplication = applicationService.createApplication(application);
        return responseService.toResponse(responseService.success(createdApplication, "Application created successfully"));
    }
    
    @PostMapping("/{id}/submit")
    @Operation(summary = "Submit application for review")
    @PreAuthorize("hasPermission('APPLICATION', 'UPDATE')")
    public ResponseEntity<ApiResponse<Application>> submitApplication(@PathVariable String id) {
        log.info("Submitting application: {}", id);
        Application application = applicationService.submitApplication(id);
        return responseService.toResponse(responseService.success(application, "Application submitted successfully"));
    }
    
    @PostMapping("/{id}/approve")
    @Operation(summary = "Approve application")
    @PreAuthorize("hasPermission('APPLICATION', 'APPROVE')")
    public ResponseEntity<ApiResponse<Application>> approveApplication(
            @PathVariable String id,
            @RequestParam String reviewerId,
            @RequestParam Application.ReviewerRole reviewerRole,
            @RequestBody(required = false) String comments) {
        log.info("Approving application: {} by reviewer: {}", id, reviewerId);
        Application application = applicationService.approveApplication(id, reviewerId, reviewerRole, comments);
        return responseService.toResponse(responseService.success(application, "Application approved successfully"));
    }
    
    @PostMapping("/{id}/reject")
    @Operation(summary = "Reject application")
    @PreAuthorize("hasPermission('APPLICATION', 'APPROVE')")
    public ResponseEntity<ApiResponse<Application>> rejectApplication(
            @PathVariable String id,
            @RequestParam String reviewerId,
            @RequestParam Application.ReviewerRole reviewerRole,
            @RequestBody String reason) {
        log.info("Rejecting application: {} by reviewer: {}", id, reviewerId);
        Application application = applicationService.rejectApplication(id, reviewerId, reviewerRole, reason);
        return responseService.toResponse(responseService.success(application, "Application rejected successfully"));
    }
    
    @PostMapping("/{id}/return-for-revision")
    @Operation(summary = "Return application for customer revision")
    @PreAuthorize("hasPermission('APPLICATION', 'APPROVE')")
    public ResponseEntity<ApiResponse<Application>> returnForRevision(
            @PathVariable String id,
            @RequestParam String reviewerId,
            @RequestParam Application.ReviewerRole reviewerRole,
            @RequestBody String instructions) {
        log.info("Returning application for revision: {} by reviewer: {}", id, reviewerId);
        Application application = applicationService.returnForRevision(id, reviewerId, reviewerRole, instructions);
        return responseService.toResponse(responseService.success(application, "Application returned for revision"));
    }
    
    // Field Data Management
    
    @GetMapping("/{id}/fields")
    @Operation(summary = "Get all field data for application")
    @PreAuthorize("hasPermission('APPLICATION', 'READ')")
    public ResponseEntity<ApiResponse<List<ApplicationFieldData>>> getApplicationFields(@PathVariable String id) {
        log.info("Getting field data for application: {}", id);
        List<ApplicationFieldData> fieldData = applicationService.getApplicationFields(id);
        return responseService.toResponse(responseService.success(fieldData, "Application fields retrieved successfully"));
    }
    
    @PostMapping("/{id}/fields")
    @Operation(summary = "Save field data for application")
    @PreAuthorize("hasPermission('APPLICATION', 'UPDATE')")
    public ResponseEntity<ApiResponse<ApplicationFieldData>> saveFieldData(
            @PathVariable String id,
            @RequestBody Map<String, Object> fieldData) {
        log.info("Saving field data for application: {}", id);
        ApplicationFieldData savedData = applicationService.saveFieldData(id, fieldData);
        return responseService.toResponse(responseService.success(savedData, "Field data saved successfully"));
    }
    
    @PostMapping("/{id}/fields/{fieldId}/approve")
    @Operation(summary = "Approve specific field")
    @PreAuthorize("hasPermission('APPLICATION', 'APPROVE')")
    public ResponseEntity<ApiResponse<ApplicationFieldData>> approveField(
            @PathVariable String id,
            @PathVariable String fieldId,
            @RequestParam String reviewerId,
            @RequestParam ApplicationFieldData.ReviewerRole reviewerRole) {
        log.info("Approving field: {} for application: {} by reviewer: {}", fieldId, id, reviewerId);
        ApplicationFieldData fieldData = applicationService.approveField(id, fieldId, reviewerId, reviewerRole);
        return responseService.toResponse(responseService.success(fieldData, "Field approved successfully"));
    }
    
    @PostMapping("/{id}/fields/{fieldId}/reject")
    @Operation(summary = "Reject specific field")
    @PreAuthorize("hasPermission('APPLICATION', 'APPROVE')")
    public ResponseEntity<ApiResponse<ApplicationFieldData>> rejectField(
            @PathVariable String id,
            @PathVariable String fieldId,
            @RequestParam String reviewerId,
            @RequestParam ApplicationFieldData.ReviewerRole reviewerRole,
            @RequestBody String reason) {
        log.info("Rejecting field: {} for application: {} by reviewer: {}", fieldId, id, reviewerId);
        ApplicationFieldData fieldData = applicationService.rejectField(id, fieldId, reviewerId, reviewerRole, reason);
        return responseService.toResponse(responseService.success(fieldData, "Field rejected successfully"));
    }
    
    @PostMapping("/{id}/fields/{fieldId}/revise")
    @Operation(summary = "Admin revise field value")
    @PreAuthorize("hasPermission('APPLICATION', 'APPROVE')")
    public ResponseEntity<ApiResponse<ApplicationFieldData>> reviseField(
            @PathVariable String id,
            @PathVariable String fieldId,
            @RequestParam String reviewerId,
            @RequestParam String newValue,
            @RequestBody String reason) {
        log.info("Revising field: {} for application: {} by reviewer: {}", fieldId, id, reviewerId);
        ApplicationFieldData fieldData = applicationService.reviseField(id, fieldId, reviewerId, newValue, reason);
        return responseService.toResponse(responseService.success(fieldData, "Field revised successfully"));
    }
    
    // Frontend-Optimized Endpoints
    
    @GetMapping("/{id}/form")
    @Operation(summary = "Get application form organized by steps and sections for customer interface")
    @PreAuthorize("hasPermission('APPLICATION', 'READ')")
    public ResponseEntity<ApiResponse<CustomerFormDto>> getApplicationForm(@PathVariable String id) {
        log.info("Getting application form: {}", id);
        Application application = applicationService.getApplicationById(id)
            .orElseThrow(() -> new IllegalArgumentException("Application not found: " + id));
        List<ApplicationFieldData> fieldDataList = applicationService.getApplicationFieldData(id);
        
        CustomerFormDto customerForm = applicationMapper.toCustomerFormDto(application, fieldDataList);
        return responseService.toResponse(responseService.success(customerForm, "Application form retrieved successfully"));
    }
    
    @GetMapping("/{id}/review")
    @Operation(summary = "Get application for admin review with complete field data and approval controls")
    @PreAuthorize("hasPermission('APPLICATION', 'REVIEW')")
    public ResponseEntity<ApiResponse<AdminReviewDto>> getApplicationForReview(
            @PathVariable String id,
            @RequestParam(required = false) String currentUserId) {
        log.info("Getting application for review: {} by user: {}", id, currentUserId);
        Application application = applicationService.getApplicationById(id)
            .orElseThrow(() -> new IllegalArgumentException("Application not found: " + id));
        List<ApplicationFieldData> fieldDataList = applicationService.getApplicationFieldData(id);
        
        AdminReviewDto adminReview = applicationMapper.toAdminReviewDto(application, fieldDataList, currentUserId);
        return responseService.toResponse(responseService.success(adminReview, "Application review data retrieved successfully"));
    }
    
    @GetMapping("/{id}/details")
    @Operation(summary = "Get application with complete details including all field data")
    @PreAuthorize("hasPermission('APPLICATION', 'READ')")
    public ResponseEntity<ApiResponse<ApplicationDto>> getApplicationDetails(@PathVariable String id) {
        log.info("Getting application details: {}", id);
        Application application = applicationService.getApplicationById(id)
            .orElseThrow(() -> new IllegalArgumentException("Application not found: " + id));
        List<ApplicationFieldData> fieldDataList = applicationService.getApplicationFieldData(id);
        
        ApplicationDto applicationDto = applicationMapper.toApplicationDto(application, fieldDataList);
        return responseService.toResponse(responseService.success(applicationDto, "Application details retrieved successfully"));
    }
    
    @GetMapping("/details")
    @Operation(summary = "Get all applications with complete details for admin dashboard")
    @PreAuthorize("hasPermission('APPLICATION', 'READ')")
    public ResponseEntity<ApiResponse<Page<ApplicationDto>>> getApplicationsWithDetails(@CriteriaParam Criteria criteria, Pageable pageable) {
        log.info("Getting applications with details - criteria: {} pagination: {}", criteria, pageable);
        Page<Application> applications = applicationService.getApplications(criteria, pageable);
        
        // Convert each application to DTO with field data
        Page<ApplicationDto> applicationDtos = applications.map(app -> {
            List<ApplicationFieldData> fieldDataList = applicationService.getApplicationFieldData(app.getId());
            return applicationMapper.toApplicationDto(app, fieldDataList);
        });
        
        return responseService.toResponse(responseService.success(applicationDtos, "Applications with details retrieved successfully"));
    }
    
    @GetMapping("/my-applications/{applicantId}")
    @Operation(summary = "Get customer's own applications for self-service portal")
    @PreAuthorize("hasPermission('APPLICATION', 'READ')")
    public ResponseEntity<ApiResponse<List<CustomerFormDto>>> getMyApplications(@PathVariable String applicantId) {
        log.info("Getting my applications for customer: {}", applicantId);
        List<Application> applications = applicationService.getApplicationsByApplicant(applicantId);
        
        List<CustomerFormDto> customerForms = applications.stream()
            .map(app -> {
                List<ApplicationFieldData> fieldDataList = applicationService.getApplicationFieldData(app.getId());
                return applicationMapper.toCustomerFormDto(app, fieldDataList);
            })
            .toList();
        
        return responseService.toResponse(responseService.success(customerForms, "My applications retrieved successfully"));
    }
}