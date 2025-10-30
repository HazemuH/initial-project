package com.biomedilab.gateway.auth.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * DTO for creating and updating security policies
 */
@Data
public class SecurityPolicyRequest {
    
    @NotBlank(message = "Policy name is required")
    @Size(min = 3, max = 128, message = "Policy name must be between 3 and 128 characters")
    private String policyName;
    
    @Min(value = 1, message = "Max failed attempts must be at least 1")
    @Max(value = 20, message = "Max failed attempts cannot exceed 20")
    private Integer maxFailedAttempts = 5;
    
    @Min(value = 1, message = "Min idle time must be at least 1 minute")
    @Max(value = 1440, message = "Min idle time cannot exceed 1440 minutes (24 hours)")
    private Integer minIdleTimeMinutes = 15;
    
    @Min(value = 1, message = "Account lockout duration must be at least 1 minute")
    @Max(value = 1440, message = "Account lockout duration cannot exceed 1440 minutes (24 hours)")
    private Integer accountLockoutDurationMinutes = 30;
    
    @Min(value = 1, message = "Password expiry must be at least 1 day")
    @Max(value = 365, message = "Password expiry cannot exceed 365 days")
    private Integer passwordExpiryDays = 90;
    
    @Min(value = 1, message = "Session timeout must be at least 1 minute")
    @Max(value = 1440, message = "Session timeout cannot exceed 1440 minutes (24 hours)")
    private Integer sessionTimeoutMinutes = 15;
    
    @Min(value = 1, message = "Refresh token validity must be at least 1 day")
    @Max(value = 365, message = "Refresh token validity cannot exceed 365 days")
    private Integer refreshTokenValidityDays = 14;
    
    @Min(value = 1, message = "Access token validity must be at least 1 minute")
    @Max(value = 1440, message = "Access token validity cannot exceed 1440 minutes (24 hours)")
    private Integer accessTokenValidityMinutes = 15;
    
    private Boolean isActive = true;
} 