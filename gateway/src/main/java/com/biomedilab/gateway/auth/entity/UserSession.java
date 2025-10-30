package com.biomedilab.gateway.auth.entity;

import com.biomedilab.common.base.entity.BaseEntity;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(
    name = "user_sessions",
    indexes = {
        @Index(name = "idx_user_sessions_session_token", columnList = "session_token"),
        @Index(name = "idx_user_sessions_refresh_token", columnList = "refresh_token"),
        @Index(name = "idx_user_sessions_user_id", columnList = "user_id"),
        @Index(name = "idx_user_sessions_ip_address", columnList = "ip_address"),
        @Index(name = "idx_user_sessions_login_time", columnList = "login_time"),
        @Index(name = "idx_user_sessions_expires_at", columnList = "expires_at"),
        @Index(name = "idx_user_sessions_is_active", columnList = "is_active")
    }
)
@EntityListeners(AuditingEntityListener.class)
public class UserSession extends BaseEntity {

    private static final long serialVersionUID = 1L;

    public static final String CLASS_NAME = "USER_SESSION";

    @Column(name = "session_token", nullable = false, length = 2048)
    @NotNull(message = "Session token is required")
    private String sessionToken;

    @Column(name = "refresh_token", nullable = false, length = 2048)
    @NotNull(message = "Refresh token is required")
    private String refreshToken;

    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false, foreignKey = @ForeignKey(name = "fk_user_sessions_user_id"))
    @NotNull(message = "User is required")
    private User user;

    @Column(name = "ip_address", length = 45)
    private String ipAddress;

    @Column(name = "user_agent", length = 512)
    private String userAgent;

    @Column(name = "login_time", nullable = false)
    @NotNull(message = "Login time is required")
    private LocalDateTime loginTime;

    @Column(name = "last_activity")
    private LocalDateTime lastActivity;

    @Column(name = "expires_at", nullable = false)
    @NotNull(message = "Expires at is required")
    private LocalDateTime expiresAt;

    @Column(name = "refresh_expires_at", nullable = false)
    @NotNull(message = "Refresh expires at is required")
    private LocalDateTime refreshExpiresAt;

    @Column(name = "is_active", nullable = false)
    private Boolean isActive = true;

    // Business logic methods
    public void updateLastActivity() {
        this.lastActivity = LocalDateTime.now();
    }

    public boolean isExpired() {
        return LocalDateTime.now().isAfter(this.expiresAt);
    }

    public boolean isRefreshExpired() {
        return LocalDateTime.now().isAfter(this.refreshExpiresAt);
    }
} 