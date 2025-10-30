package com.biomedilab.gateway.user.entity;

import com.biomedilab.gateway.auth.entity.User;
import com.biomedilab.common.base.entity.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * User Session Entity
 * Tracks user sessions for security and audit purposes
 */
@Entity(name = "GatewayUserSession")
@Table(name = "user_sessions", indexes = {
    @Index(name = "idx_user_session_session_id", columnList = "session_id", unique = true),
    @Index(name = "idx_user_session_user_id", columnList = "user_id"),
    @Index(name = "idx_user_session_created_at", columnList = "created_at"),
    @Index(name = "idx_user_session_expires_at", columnList = "expires_at"),
    @Index(name = "idx_user_session_is_active", columnList = "is_active")
})
@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
public class UserSession extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @Column(name = "session_id", length = 255, unique = true, nullable = false)
    private String sessionId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false, foreignKey = @ForeignKey(name = "fk_user_session_user"))
    private User user;

    @Column(name = "access_token", columnDefinition = "TEXT")
    private String accessToken;

    @Column(name = "refresh_token", columnDefinition = "TEXT")
    private String refreshToken;

    @Column(name = "client_ip", length = 45)
    private String clientIp;

    @Column(name = "user_agent", length = 500)
    private String userAgent;

    @Column(name = "login_at", nullable = false)
    private LocalDateTime loginAt;

    @Column(name = "last_activity_at")
    private LocalDateTime lastActivityAt;

    @Column(name = "expires_at", nullable = false)
    private LocalDateTime expiresAt;

    @Column(name = "logout_at")
    private LocalDateTime logoutAt;

    @Column(name = "logout_reason", length = 100)
    private String logoutReason;

    @Column(name = "is_active", nullable = false)
    private Boolean isActive = true;

    @Column(name = "session_type", length = 50)
    @Enumerated(EnumType.STRING)
    private SessionType sessionType = SessionType.WEB;

    @Column(name = "device_info", length = 500)
    private String deviceInfo;

    @Column(name = "location_info", length = 500)
    private String locationInfo;

    /**
     * Session type enumeration
     */
    public enum SessionType {
        WEB,            // Web browser session
        MOBILE,         // Mobile app session
        API,            // API token session
        DESKTOP         // Desktop application session
    }

    /**
     * Check if session is expired
     */
    public boolean isExpired() {
        return LocalDateTime.now().isAfter(expiresAt);
    }

    /**
     * Check if session is active
     */
    public boolean isSessionActive() {
        return Boolean.TRUE.equals(isActive) && !isExpired() && logoutAt == null;
    }

    /**
     * Update last activity
     */
    public void updateLastActivity() {
        this.lastActivityAt = LocalDateTime.now();
    }

    /**
     * Logout session
     */
    @SuppressWarnings("PMD.NullAssignment")
    public void logout(String reason) {
        this.logoutAt = LocalDateTime.now();
        this.logoutReason = reason;
        this.isActive = false;
    }

    /**
     * Invalidate session
     */
    @SuppressWarnings("PMD.NullAssignment")
    public void invalidate(String reason) {
        this.logoutAt = LocalDateTime.now();
        this.logoutReason = reason;
        this.isActive = false;
        this.expiresAt = LocalDateTime.now();
    }

    /**
     * Get session duration in minutes
     */
    public long getSessionDurationMinutes() {
        LocalDateTime endTime = logoutAt != null ? logoutAt : LocalDateTime.now();
        if (endTime.isBefore(loginAt)) {
            return 0;
        }
        return java.time.Duration.between(loginAt, endTime).toMinutes();
    }

    /**
     * Get remaining time in minutes
     */
    public long getRemainingTimeMinutes() {
        if (isExpired() || !isSessionActive()) {
            return 0;
        }
        return java.time.Duration.between(LocalDateTime.now(), expiresAt).toMinutes();
    }

    /**
     * Check if session needs refresh
     */
    public boolean needsRefresh(int refreshThresholdMinutes) {
        if (!isSessionActive()) {
            return false;
        }
        return getRemainingTimeMinutes() <= refreshThresholdMinutes;
    }

    /**
     * Get username for display purposes
     */
    public String getUsername() {
        return user != null ? user.getUsername() : null;
    }

    /**
     * Get user display name for display purposes
     */
    public String getUserDisplayName() {
        return user != null ? user.getFullName() : null;
    }
} 