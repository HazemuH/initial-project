package com.biomedilab.gateway.auth.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Password Reset Result DTO
 * Contains password reset information
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PasswordResetResult {
    
    private String username;
    private String temporaryPassword;
    private LocalDateTime expiresAt;
    private String resetBy;
} 