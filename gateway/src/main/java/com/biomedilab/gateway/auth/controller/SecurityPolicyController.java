package com.biomedilab.gateway.auth.controller;

import com.biomedilab.gateway.auth.dto.SecurityPolicyRequest;
import com.biomedilab.gateway.auth.dto.SecurityPolicyResponse;
import com.biomedilab.gateway.auth.entity.SecurityPolicy;
import com.biomedilab.gateway.auth.service.SecurityPolicyService;
import com.biomedilab.gateway.auth.specification.SecurityPolicySpecificationBuilder;
import com.biomedilab.common.audit.Audit;
import com.biomedilab.common.specification.annotation.CriteriaParam;
import com.biomedilab.common.specification.criteria.Criteria;
import com.biomedilab.common.web.service.ResponseService;
import com.biomedilab.common.web.wrapper.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * REST controller for security policy management
 * Provides CRUD operations for security policies
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/security-policies")
@RequiredArgsConstructor
@Tag(name = "Security Policies", description = "Security policy management endpoints")
public class SecurityPolicyController {
    
    private final SecurityPolicyService securityPolicyService;
    private final ResponseService responseService;
    private final SecurityPolicySpecificationBuilder securityPolicySpecificationBuilder;
    
    @PostMapping
    @PreAuthorize("hasPermission('SECURITY_POLICY', 'CREATE')")
    @Operation(summary = "Create a new security policy", description = "Creates a new security policy with the specified settings")
    @Audit(menu = "SECURITY_POLICY", action = "CREATE")
    public ResponseEntity<ApiResponse<SecurityPolicyResponse>> createSecurityPolicy(
            @Valid @RequestBody SecurityPolicyRequest request) {
        
        log.info("Creating new security policy: {}", request.getPolicyName());
        
        SecurityPolicy policy = securityPolicyService.create(request);
        SecurityPolicyResponse response = securityPolicyService.toResponse(policy);
        
        return responseService.toResponse(responseService.success(response, "Security policy created successfully"), HttpStatus.CREATED);
    }
    
    @GetMapping
    @PreAuthorize("hasPermission('SECURITY_POLICY', 'VIEW')")
    @Operation(summary = "Get security policies", description = "List security policies with filters and pagination")
    @Audit(menu = "SECURITY_POLICY", action = "READ")
    public ResponseEntity<ApiResponse<Page<SecurityPolicyResponse>>> getAllSecurityPolicies(
            @CriteriaParam Criteria criteria,
            @Parameter(description = "Pagination parameters") Pageable pageable) {
        Specification<SecurityPolicy> spec = criteria.toSpecification(securityPolicySpecificationBuilder);
        Page<SecurityPolicy> policies = securityPolicyService.findAll(spec, pageable);
        Page<SecurityPolicyResponse> responses = policies.map(securityPolicyService::toResponse);
        return responseService.toResponse(responseService.success(responses, "OK"));
    }
    
    @GetMapping("/active")
    @PreAuthorize("hasPermission('SECURITY_POLICY', 'VIEW')")
    @Operation(summary = "Get all active security policies", description = "Retrieves all active security policies")
    @Audit(menu = "SECURITY_POLICY", action = "READ")
    public ResponseEntity<ApiResponse<List<SecurityPolicyResponse>>> getActiveSecurityPolicies() {
        
        log.debug("Getting all active security policies");
        
        List<SecurityPolicy> policies = securityPolicyService.findAllActive();
        List<SecurityPolicyResponse> responses = securityPolicyService.toResponseList(policies);
        
        return responseService.toResponse(responseService.success(responses, "Active security policies retrieved successfully"));
    }
    
    @GetMapping("/{id}")
    @PreAuthorize("hasPermission('SECURITY_POLICY', 'VIEW')")
    @Operation(summary = "Get security policy by ID", description = "Retrieves a specific security policy by its ID")
    @Audit(menu = "SECURITY_POLICY", action = "READ")
    public ResponseEntity<ApiResponse<SecurityPolicyResponse>> getSecurityPolicyById(
            @Parameter(description = "Security policy ID") @PathVariable("id") SecurityPolicy policy) {
        
        log.debug("Getting security policy by ID: {}", policy.getId());
        
        SecurityPolicyResponse response = securityPolicyService.toResponse(policy);
        
        return responseService.toResponse(responseService.success(response, "Security policy retrieved successfully"));
    }
    
    @GetMapping("/name/{policyName}")
    @PreAuthorize("hasPermission('SECURITY_POLICY', 'VIEW')")
    @Operation(summary = "Get security policy by name", description = "Retrieves a specific security policy by its name")
    @Audit(menu = "SECURITY_POLICY", action = "READ")
    public ResponseEntity<ApiResponse<SecurityPolicyResponse>> getSecurityPolicyByName(
            @Parameter(description = "Security policy name") @PathVariable String policyName) {
        
        log.debug("Getting security policy by name: {}", policyName);
        
        SecurityPolicy policy = securityPolicyService.findByPolicyName(policyName)
            .orElseThrow(() -> new IllegalArgumentException("Security policy not found: " + policyName));
        
        SecurityPolicyResponse response = securityPolicyService.toResponse(policy);
        
        return responseService.toResponse(responseService.success(response, "Security policy retrieved successfully"));
    }
    
    @GetMapping("/default")
    @PreAuthorize("hasPermission('SECURITY_POLICY', 'VIEW')")
    @Operation(summary = "Get default security policy", description = "Retrieves the default security policy")
    @Audit(menu = "SECURITY_POLICY", action = "READ")
    public ResponseEntity<ApiResponse<SecurityPolicyResponse>> getDefaultSecurityPolicy() {
        
        log.debug("Getting default security policy");
        
        SecurityPolicy policy = securityPolicyService.findDefaultPolicy();
        SecurityPolicyResponse response = securityPolicyService.toResponse(policy);
        
        return responseService.toResponse(responseService.success(response, "Default security policy retrieved successfully"));
    }
    
    @PutMapping("/{id}")
    @PreAuthorize("hasPermission('SECURITY_POLICY', 'UPDATE')")
    @Operation(summary = "Update security policy", description = "Updates an existing security policy")
    @Audit(menu = "SECURITY_POLICY", action = "UPDATE")
    public ResponseEntity<ApiResponse<SecurityPolicyResponse>> updateSecurityPolicy(
            @Parameter(description = "Security policy ID") @PathVariable("id") SecurityPolicy policy,
            @Valid @RequestBody SecurityPolicyRequest request) {
        
        log.info("Updating security policy with ID: {}", policy.getId());
        
        SecurityPolicy updatedPolicy = securityPolicyService.update(policy, request);
        SecurityPolicyResponse response = securityPolicyService.toResponse(updatedPolicy);
        
        return responseService.toResponse(responseService.success(response, "Security policy updated successfully"));
    }
    
    @DeleteMapping("/{id}")
    @PreAuthorize("hasPermission('SECURITY_POLICY', 'DELETE')")
    @Operation(summary = "Delete security policy", description = "Deletes a security policy (cannot delete default policy)")
    @Audit(menu = "SECURITY_POLICY", action = "DELETE")
    public ResponseEntity<ApiResponse<Void>> deleteSecurityPolicy(
            @Parameter(description = "Security policy ID") @PathVariable("id") SecurityPolicy policy) {
        
        log.info("Deleting security policy with ID: {}", policy.getId());
        
        securityPolicyService.delete(policy);
        
        return responseService.toResponse(responseService.success(null, "Security policy deleted successfully"), HttpStatus.NO_CONTENT);
    }
    
    @PostMapping("/{id}/activate")
    @PreAuthorize("hasPermission('SECURITY_POLICY', 'UPDATE')")
    @Operation(summary = "Activate security policy", description = "Activates a security policy")
    @Audit(menu = "SECURITY_POLICY", action = "ACTIVATE")
    public ResponseEntity<ApiResponse<Void>> activateSecurityPolicy(
            @Parameter(description = "Security policy ID") @PathVariable("id") SecurityPolicy policy) {
        
        log.info("Activating security policy with ID: {}", policy.getId());
        
        securityPolicyService.activate(policy);
        
        return responseService.toResponse(responseService.success(null, "Security policy activated successfully"));
    }
    
    @PostMapping("/{id}/deactivate")
    @PreAuthorize("hasPermission('SECURITY_POLICY', 'UPDATE')")
    @Operation(summary = "Deactivate security policy", description = "Deactivates a security policy (cannot deactivate default policy)")
    @Audit(menu = "SECURITY_POLICY", action = "DEACTIVATE")
    public ResponseEntity<ApiResponse<Void>> deactivateSecurityPolicy(
            @Parameter(description = "Security policy ID") @PathVariable("id") SecurityPolicy policy) {
        
        log.info("Deactivating security policy with ID: {}", policy.getId());
        
        securityPolicyService.deactivate(policy);
        
        return responseService.toResponse(responseService.success(null, "Security policy deactivated successfully"));
    }
    
    @GetMapping("/check-name/{policyName}")
    @PreAuthorize("hasPermission('SECURITY_POLICY', 'VIEW')")
    @Operation(summary = "Check if policy name exists", description = "Checks if a security policy name already exists")
    @Audit(menu = "SECURITY_POLICY", action = "READ")
    public ResponseEntity<ApiResponse<Boolean>> checkPolicyNameExists(
            @Parameter(description = "Security policy name to check") @PathVariable String policyName) {
        
        log.debug("Checking if security policy name exists: {}", policyName);
        
        boolean exists = securityPolicyService.existsByPolicyName(policyName);
        
        return responseService.toResponse(responseService.success(exists, "Policy name existence checked successfully"));
    }
} 