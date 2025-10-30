package com.biomedilab.gateway.auth.service;

import com.biomedilab.gateway.auth.dto.SecurityPolicyRequest;
import com.biomedilab.gateway.auth.dto.SecurityPolicyResponse;
import com.biomedilab.gateway.auth.entity.SecurityPolicy;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;

import java.util.List;
import java.util.Optional;

/**
 * Service interface for security policy management
 * Provides CRUD operations and business logic for security policies
 */
public interface SecurityPolicyService {
    
    /**
     * Create a new security policy
     * 
     * @param request security policy creation request
     * @return created security policy
     */
    SecurityPolicy create(SecurityPolicyRequest request);
    
    /**
     * Update an existing security policy
     * 
     * @param policy existing security policy
     * @param request update request
     * @return updated security policy
     */
    SecurityPolicy update(SecurityPolicy policy, SecurityPolicyRequest request);
    
    /**
     * Delete a security policy
     * 
     * @param policy security policy to delete
     */
    void delete(SecurityPolicy policy);
    
    /**
     * Find security policy by ID
     * 
     * @param id security policy ID
     * @return optional security policy
     */
    Optional<SecurityPolicy> findById(String id);
    
    /**
     * Find security policy by name
     * 
     * @param policyName policy name
     * @return optional security policy
     */
    Optional<SecurityPolicy> findByPolicyName(String policyName);
    
    /**
     * Find all security policies with pagination
     * 
     * @param pageable pagination parameters
     * @return page of security policies
     */
    Page<SecurityPolicy> findAll(Pageable pageable);

    Page<SecurityPolicy> findAll(Specification<SecurityPolicy> specification, Pageable pageable);
    
    /**
     * Find all active security policies
     * 
     * @return list of active security policies
     */
    List<SecurityPolicy> findAllActive();
    
    /**
     * Find the default security policy
     * 
     * @return default security policy
     * @throws RuntimeException if default policy not found
     */
    SecurityPolicy findDefaultPolicy();
    
    /**
     * Activate a security policy
     * 
     * @param policy security policy to activate
     */
    void activate(SecurityPolicy policy);
    
    /**
     * Deactivate a security policy
     * 
     * @param policy security policy to deactivate
     */
    void deactivate(SecurityPolicy policy);
    
    /**
     * Check if a policy name already exists
     * 
     * @param policyName policy name to check
     * @return true if policy name exists
     */
    boolean existsByPolicyName(String policyName);
    
    /**
     * Get security policy response DTO
     * 
     * @param policy security policy entity
     * @return security policy response DTO
     */
    SecurityPolicyResponse toResponse(SecurityPolicy policy);
    
    /**
     * Get security policy response DTOs for a list of policies
     * 
     * @param policies list of security policy entities
     * @return list of security policy response DTOs
     */
    List<SecurityPolicyResponse> toResponseList(List<SecurityPolicy> policies);
} 