package com.biomedilab.gateway.auth.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Account Validation Result DTO
 * Contains account validation status and details
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class AccountValidationResult {
    
    private boolean isValid;
    private String reason;
    private String accountStatus;
    private boolean isExpired;
    private boolean isPasswordChangeForced;
    private boolean isAccountLocked;
    private LocalDateTime lockoutExpiresAt;
} 