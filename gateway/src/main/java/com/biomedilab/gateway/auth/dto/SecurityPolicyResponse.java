package com.biomedilab.gateway.auth.dto;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * DTO for security policy responses
 */
@Data
public class SecurityPolicyResponse {
    
    private String id;
    private String policyName;
    private Integer maxFailedAttempts;
    private Integer minIdleTimeMinutes;
    private Integer accountLockoutDurationMinutes;
    private Integer passwordExpiryDays;
    private Integer sessionTimeoutMinutes;
    private Integer refreshTokenValidityDays;
    private Integer accessTokenValidityMinutes;
    private Boolean isActive;
    private LocalDateTime createdAt;
    private String createdBy;
    private LocalDateTime updatedAt;
    private String updatedBy;
    
    /**
     * Check if this is the default policy
     * 
     * @return true if this is the default policy
     */
    public boolean isDefaultPolicy() {
        return "DEFAULT_POLICY".equals(policyName);
    }
} 