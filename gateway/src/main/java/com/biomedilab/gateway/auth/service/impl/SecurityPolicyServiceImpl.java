package com.biomedilab.gateway.auth.service.impl;

import com.biomedilab.gateway.auth.dto.SecurityPolicyRequest;
import com.biomedilab.gateway.auth.dto.SecurityPolicyResponse;
import com.biomedilab.gateway.auth.entity.SecurityPolicy;
import com.biomedilab.gateway.auth.repository.SecurityPolicyRepository;
import com.biomedilab.gateway.auth.service.SecurityPolicyService;
import com.biomedilab.common.util.BeanCopyUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.Assert;
import com.biomedilab.gateway.common.exception.BusinessException;
import com.biomedilab.gateway.auth.exception.SecurityPolicyErrorCode;
import org.springframework.http.HttpStatus;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Service implementation for security policy management
 * Provides CRUD operations and business logic for security policies
 */
@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class SecurityPolicyServiceImpl implements SecurityPolicyService {
    
    private final SecurityPolicyRepository securityPolicyRepository;
    
    @Override
    public SecurityPolicy create(SecurityPolicyRequest request) {
        Assert.notNull(request, "SecurityPolicyRequest cannot be null");
        Assert.hasText(request.getPolicyName(), "Policy name cannot be empty");
        
        log.info("Creating new security policy with name: {}", request.getPolicyName());
        
        // Check if policy name already exists
        if (existsByPolicyName(request.getPolicyName())) {
            log.warn("Security policy name already exists: {}", request.getPolicyName());
            throw new BusinessException("Security policy name already exists: " + request.getPolicyName(), SecurityPolicyErrorCode.SECURITY_POLICY_NAME_CONFLICT.name(), HttpStatus.CONFLICT);
        }
        
        SecurityPolicy policy = new SecurityPolicy();
        BeanCopyUtil.copyPropertiesExcludeNull(request, policy);
        
        SecurityPolicy createdPolicy = securityPolicyRepository.save(policy);
        log.info("Security policy created successfully with ID: {}", createdPolicy.getId());
        
        return createdPolicy;
    }
    
    @Override
    public SecurityPolicy update(SecurityPolicy policy, SecurityPolicyRequest request) {
        Assert.notNull(policy, "SecurityPolicy cannot be null");
        Assert.notNull(request, "SecurityPolicyRequest cannot be null");
        
        log.info("Updating security policy with ID: {}", policy.getId());
        
        // Check if trying to rename to an existing name (excluding current policy)
        if (!policy.getPolicyName().equals(request.getPolicyName()) && 
            existsByPolicyName(request.getPolicyName())) {
            log.warn("Security policy name already exists: {}", request.getPolicyName());
            throw new BusinessException("Security policy name already exists: " + request.getPolicyName(), SecurityPolicyErrorCode.SECURITY_POLICY_NAME_CONFLICT.name(), HttpStatus.CONFLICT);
        }
        
        // Prevent updating default policy name
        if (policy.isDefaultPolicy() && !policy.getPolicyName().equals(request.getPolicyName())) {
            log.warn("Cannot rename default security policy");
            throw new BusinessException("Cannot rename default security policy", SecurityPolicyErrorCode.SECURITY_POLICY_RENAME_FORBIDDEN.name(), HttpStatus.FORBIDDEN);
        }
        
        // Use BeanCopyUtil to copy non-null properties safely
        BeanCopyUtil.copyPropertiesExcludeNull(request, policy);
        
        SecurityPolicy updatedPolicy = securityPolicyRepository.save(policy);
        log.info("Security policy updated successfully with ID: {}", updatedPolicy.getId());
        
        return updatedPolicy;
    }
    
    @Override
    public void delete(SecurityPolicy policy) {
        Assert.notNull(policy, "SecurityPolicy cannot be null");
        
        log.info("Deleting security policy with ID: {}", policy.getId());
        
        // Prevent deletion of default policy
        if (policy.isDefaultPolicy()) {
            log.warn("Cannot delete default security policy");
            throw new BusinessException("Cannot delete default security policy", SecurityPolicyErrorCode.SECURITY_POLICY_DELETE_FORBIDDEN.name(), HttpStatus.FORBIDDEN);
        }
        
        securityPolicyRepository.delete(policy);
        log.info("Security policy deleted successfully with ID: {}", policy.getId());
    }
    
    @Override
    @Transactional(readOnly = true)
    public Optional<SecurityPolicy> findById(String id) {
        Assert.hasText(id, "Security policy ID cannot be empty");
        
        log.debug("Finding security policy by ID: {}", id);
        return securityPolicyRepository.findById(id);
    }
    
    @Override
    @Transactional(readOnly = true)
    public Optional<SecurityPolicy> findByPolicyName(String policyName) {
        Assert.hasText(policyName, "Policy name cannot be empty");
        
        log.debug("Finding security policy by name: {}", policyName);
        return securityPolicyRepository.findByPolicyName(policyName);
    }
    
    @Override
    @Transactional(readOnly = true)
    public Page<SecurityPolicy> findAll(Pageable pageable) {
        Assert.notNull(pageable, "Pageable cannot be null");
        
        log.debug("Finding all security policies with pageable: {}", pageable);
        return securityPolicyRepository.findAll(pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<SecurityPolicy> findAll(Specification<SecurityPolicy> specification, Pageable pageable) {
        Assert.notNull(pageable, "Pageable cannot be null");
        return securityPolicyRepository.findAll(specification, pageable);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<SecurityPolicy> findAllActive() {
        log.debug("Finding all active security policies");
        return securityPolicyRepository.findByActiveTrue();
    }
    
    @Override
    @Transactional(readOnly = true)
    public SecurityPolicy findDefaultPolicy() {
        log.debug("Finding default security policy");
        return securityPolicyRepository.findDefaultPolicy()
            .orElseThrow(() -> new BusinessException("Default security policy not found", SecurityPolicyErrorCode.SECURITY_POLICY_NOT_FOUND.name(), HttpStatus.NOT_FOUND));
    }
    
    @Override
    public void activate(SecurityPolicy policy) {
        Assert.notNull(policy, "SecurityPolicy cannot be null");
        
        log.info("Activating security policy with ID: {}", policy.getId());
        
        policy.setActive(true);
        securityPolicyRepository.save(policy);
        log.info("Security policy activated successfully with ID: {}", policy.getId());
    }
    
    @Override
    public void deactivate(SecurityPolicy policy) {
        Assert.notNull(policy, "SecurityPolicy cannot be null");
        
        log.info("Deactivating security policy with ID: {}", policy.getId());
        
        // Prevent deactivation of default policy
        if (policy.isDefaultPolicy()) {
            log.warn("Cannot deactivate default security policy");
            throw new BusinessException("Cannot deactivate default security policy", SecurityPolicyErrorCode.SECURITY_POLICY_DELETE_FORBIDDEN.name(), HttpStatus.FORBIDDEN);
        }
        
        policy.setActive(false);
        securityPolicyRepository.save(policy);
        log.info("Security policy deactivated successfully with ID: {}", policy.getId());
    }
    
    @Override
    @Transactional(readOnly = true)
    public boolean existsByPolicyName(String policyName) {
        Assert.hasText(policyName, "Policy name cannot be empty");
        
        log.debug("Checking if security policy exists by name: {}", policyName);
        return securityPolicyRepository.existsByPolicyName(policyName);
    }
    
    @Override
    public SecurityPolicyResponse toResponse(SecurityPolicy policy) {
        Assert.notNull(policy, "SecurityPolicy cannot be null");
        
        SecurityPolicyResponse response = new SecurityPolicyResponse();
        BeanCopyUtil.copyPropertiesExcludeNull(policy, response);
        
        return response;
    }
    
    @Override
    public List<SecurityPolicyResponse> toResponseList(List<SecurityPolicy> policies) {
        Assert.notNull(policies, "Policies list cannot be null");
        
        return policies.stream()
            .map(this::toResponse)
            .collect(Collectors.toList());
    }
} 