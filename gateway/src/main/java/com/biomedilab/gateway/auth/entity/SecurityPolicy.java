package com.biomedilab.gateway.auth.entity;

import com.biomedilab.common.base.entity.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

/**
 * Security Policy Entity
 * Defines security parameters for the BIOMEDILAB API system
 * Includes superadmin-specific security rules
 */
@Data
@Entity
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
@Table(name = "security_policies")
@EntityListeners(AuditingEntityListener.class)
@Getter
@Setter
public class SecurityPolicy extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @NotNull(message = "Policy name is required")
    @Column(name = "policy_name", nullable = false, unique = true, length = 128)
    private String policyName;

    @Column(name = "policy_description", columnDefinition = "TEXT")
    private String policyDescription;

    @NotNull(message = "Max failed login attempts is required")
    @Min(value = 1, message = "Max failed attempts must be at least 1")
    @Max(value = 10, message = "Max failed attempts cannot exceed 10")
    @Column(name = "max_failed_attempts", nullable = false)
    private Integer maxFailedAttempts;

    @NotNull(message = "Session timeout is required")
    @Min(value = 5, message = "Session timeout must be at least 5 minutes")
    @Max(value = 1440, message = "Session timeout cannot exceed 1440 minutes (24 hours)")
    @Column(name = "session_timeout_minutes", nullable = false)
    private Integer sessionTimeoutMinutes;

    @NotNull(message = "Access token validity is required")
    @Min(value = 5, message = "Access token validity must be at least 5 minutes")
    @Max(value = 1440, message = "Access token validity cannot exceed 1440 minutes (24 hours)")
    @Column(name = "access_token_validity_minutes", nullable = false)
    private Integer accessTokenValidityMinutes;

    @NotNull(message = "Refresh token validity is required")
    @Min(value = 1, message = "Refresh token validity must be at least 1 day")
    @Max(value = 365, message = "Refresh token validity cannot exceed 365 days")
    @Column(name = "refresh_token_validity_days", nullable = false)
    private Integer refreshTokenValidityDays;

    @NotNull(message = "Min idle activity time is required")
    @Min(value = 1, message = "Min idle time must be at least 1 minute")
    @Max(value = 1440, message = "Min idle time cannot exceed 1440 minutes (24 hours)")
    @Column(name = "min_idle_activity_minutes", nullable = false)
    private Integer minIdleActivityMinutes;

    @NotNull(message = "Password complexity is required")
    @Min(value = 8, message = "Password complexity must be at least 8 characters")
    @Max(value = 128, message = "Password complexity cannot exceed 128 characters")
    @Column(name = "password_min_length", nullable = false)
    private Integer passwordMinLength;

    @NotNull(message = "Password expiry days is required")
    @Min(value = 0, message = "Password expiry days must be at least 0 (no expiry)")
    @Max(value = 365, message = "Password expiry days cannot exceed 365 days")
    @Column(name = "password_expiry_days", nullable = false)
    private Integer passwordExpiryDays;

    @NotNull(message = "Account lockout duration is required")
    @Min(value = 5, message = "Account lockout duration must be at least 5 minutes")
    @Max(value = 1440, message = "Account lockout duration cannot exceed 1440 minutes (24 hours)")
    @Column(name = "account_lockout_minutes", nullable = false)
    private Integer accountLockoutMinutes;

    @NotNull(message = "Superadmin max failed attempts is required")
    @Min(value = 1, message = "Superadmin max failed attempts must be at least 1")
    @Max(value = 5, message = "Superadmin max failed attempts cannot exceed 5")
    @Column(name = "superadmin_max_failed_attempts", nullable = false)
    private Integer superadminMaxFailedAttempts;

    @NotNull(message = "Superadmin session timeout is required")
    @Min(value = 15, message = "Superadmin session timeout must be at least 15 minutes")
    @Max(value = 480, message = "Superadmin session timeout cannot exceed 480 minutes (8 hours)")
    @Column(name = "superadmin_session_timeout_minutes", nullable = false)
    private Integer superadminSessionTimeoutMinutes;

    @NotNull(message = "LDAP connection timeout is required")
    @Min(value = 1000, message = "LDAP connection timeout must be at least 1000ms")
    @Max(value = 30000, message = "LDAP connection timeout cannot exceed 30000ms")
    @Column(name = "ldap_connection_timeout_ms", nullable = false)
    private Integer ldapConnectionTimeoutMs;

    @NotNull(message = "LDAP read timeout is required")
    @Min(value = 1000, message = "LDAP read timeout must be at least 1000ms")
    @Max(value = 30000, message = "LDAP read timeout cannot exceed 30000ms")
    @Column(name = "ldap_read_timeout_ms", nullable = false)
    private Integer ldapReadTimeoutMs;

    @NotNull(message = "Enable forgot password is required")
    @Column(name = "enable_forgot_password", nullable = false)
    private Boolean enableForgotPassword;

    @NotNull(message = "Enable user self password change is required")
    @Column(name = "enable_user_password_change", nullable = false)
    private Boolean enableUserPasswordChange;

    @NotNull(message = "Enable admin password reset is required")
    @Column(name = "enable_admin_password_reset", nullable = false)
    private Boolean enableAdminPasswordReset;

    @NotNull(message = "Policy is active status is required")
    @Column(name = "is_active", nullable = false)
    private Boolean active;

    @NotNull(message = "Default policy status is required")
    @Column(name = "is_default_policy", nullable = false)
    private Boolean defaultPolicy;

    // ========== UTILITY METHODS ==========

    /**
     * Check if forgot password is enabled
     */
    public boolean isForgotPasswordEnabled() {
        return Boolean.TRUE.equals(enableForgotPassword);
    }

    /**
     * Check if user can change their own password
     */
    public boolean isUserPasswordChangeEnabled() {
        return Boolean.TRUE.equals(enableUserPasswordChange);
    }

    /**
     * Check if admin can reset user passwords
     */
    public boolean isAdminPasswordResetEnabled() {
        return Boolean.TRUE.equals(enableAdminPasswordReset);
    }

    /**
     * Check if policy is active
     */
    public boolean isPolicyActive() {
        return Boolean.TRUE.equals(active);
    }

    /**
     * Check if this is the default policy
     */
    public boolean isDefaultPolicy() {
        return Boolean.TRUE.equals(defaultPolicy);
    }

    /**
     * Get account lockout duration in minutes
     */
    public Integer getAccountLockoutDurationMinutes() {
        return accountLockoutMinutes;
    }

    /**
     * Get min idle time in minutes
     * 
     * @return min idle time in minutes
     */
    public Integer getMinIdleTimeMinutes() {
        return this.minIdleActivityMinutes;
    }

    /**
     * Set min idle time in minutes
     */
    public void setMinIdleTimeMinutes(Integer minutes) {
        this.minIdleActivityMinutes = minutes;
    }

    /**
     * Set account lockout duration in minutes
     */
    public void setAccountLockoutDurationMinutes(Integer minutes) {
        this.accountLockoutMinutes = minutes;
    }

    /**
     * Get superadmin-specific max failed attempts
     */
    public Integer getSuperadminMaxFailedAttempts() {
        return superadminMaxFailedAttempts != null ? superadminMaxFailedAttempts : 3;
    }

    /**
     * Get superadmin-specific session timeout
     */
    public Integer getSuperadminSessionTimeoutMinutes() {
        return superadminSessionTimeoutMinutes != null ? superadminSessionTimeoutMinutes : 60;
    }

    /**
     * Get password expiry days
     */
    public Integer getPasswordExpiryDays() {
        return passwordExpiryDays != null ? passwordExpiryDays : 90;
    }

    /**
     * Check if password has expired for regular user
     */
    public boolean isUserPasswordExpired(java.time.LocalDateTime passwordLastChanged) {
        if (passwordLastChanged == null || getPasswordExpiryDays() == 0) {
            return false;
        }
        
        java.time.LocalDateTime expiryDate = passwordLastChanged.plusDays(getPasswordExpiryDays());
        return java.time.LocalDateTime.now().isAfter(expiryDate);
    }
} 