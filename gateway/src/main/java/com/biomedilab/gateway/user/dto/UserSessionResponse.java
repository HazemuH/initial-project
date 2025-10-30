package com.biomedilab.gateway.user.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * User Session Response DTO
 * Contains user session information for API responses
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserSessionResponse {
    
    private String sessionId;
    private String username;
    private String userDisplayName;
    private String clientIp;
    private String userAgent;
    private LocalDateTime loginAt;
    private LocalDateTime lastActivityAt;
    private LocalDateTime expiresAt;
    private LocalDateTime logoutAt;
    private String logoutReason;
    private Boolean isActive;
    private String sessionType;
    private String deviceInfo;
    private String locationInfo;
    private Long sessionDurationMinutes;
    private Long remainingTimeMinutes;
} 