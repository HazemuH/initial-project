package com.biomedilab.gateway.auth.entity;

import com.biomedilab.common.base.entity.BaseEntity;
import com.biomedilab.gateway.common.converter.EncryptedStringConverter;
import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;

import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * Superadmin User Entity
 * Dedicated entity for superadmin users with enhanced security
 * - Cannot be deleted
 * - Self-managed (no LDAP connection)
 * - Enhanced password security
 * - Single user restriction
 * - No password expiry (permanent passwords)
 */
@Getter
@Setter
@Entity
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
@Table(name = "superadmin_users")
public class SuperadminUser extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @NotBlank(message = "Username is required")
    @Size(min = 3, max = 50, message = "Username must be between 3 and 50 characters")
    @Column(name = "username", nullable = false, unique = true, length = 50)
    private String username;

    @NotBlank(message = "Email is required")
    @Email(message = "Email must be valid")
    @Size(max = 255, message = "Email cannot exceed 255 characters")
    @Column(name = "email", nullable = false, unique = true, length = 255)
    @Convert(converter = EncryptedStringConverter.class)
    private String email;

    @NotBlank(message = "Full name is required")
    @Size(min = 2, max = 255, message = "Full name must be between 2 and 255 characters")
    @Column(name = "full_name", nullable = false, length = 255)
    private String fullName;

    @Column(name = "password_hash", nullable = false, length = 255)
    private String passwordHash;

    @Column(name = "password_changed_at", nullable = false)
    private LocalDateTime passwordChangedAt;

    @Column(name = "last_login_at")
    private LocalDateTime lastLoginAt;

    @Column(name = "last_login_ip", length = 45)
    private String lastLoginIp;

    @Column(name = "failed_login_attempts", nullable = false)
    private Integer failedLoginAttempts = 0;

    @Column(name = "last_failed_attempt_at")
    private LocalDateTime lastFailedAttemptAt;

    @Column(name = "account_locked_at")
    private LocalDateTime accountLockedAt;

    @NotNull(message = "Account status is required")
    @Enumerated(EnumType.STRING)
    @Column(name = "account_status", nullable = false, length = 20)
    private AccountStatus accountStatus = AccountStatus.ACTIVE;

    @Column(name = "force_password_change", nullable = false)
    private Boolean forcePasswordChange = false;

    @Column(name = "session_timeout_minutes", nullable = false)
    private Integer sessionTimeoutMinutes = 60;

    @Column(name = "max_sessions", nullable = false)
    private Integer maxSessions = 1;

    @Column(name = "is_system_user", nullable = false)
    private Boolean isSystemUser = true;

    @Column(name = "deletion_protected", nullable = false)
    private Boolean deletionProtected = true;

    // ========== ENUMS ==========

    public enum AccountStatus {
        ACTIVE, LOCKED, DISABLED, EXPIRED
    }

    // ========== UTILITY METHODS ==========

    /**
     * Check if account is active
     */
    public boolean isActive() {
        return AccountStatus.ACTIVE.equals(accountStatus);
    }

    /**
     * Check if account is locked
     */
    public boolean isLocked() {
        return AccountStatus.LOCKED.equals(accountStatus);
    }

    /**
     * Check if account is disabled
     */
    public boolean isDisabled() {
        return AccountStatus.DISABLED.equals(accountStatus);
    }

    /**
     * Check if account is expired
     */
    public boolean isExpired() {
        return AccountStatus.EXPIRED.equals(accountStatus);
    }

    /**
     * Check if account can be deleted
     */
    public boolean canBeDeleted() {
        return !Boolean.TRUE.equals(deletionProtected);
    }

    /**
     * Check if account can be deactivated
     */
    public boolean canBeDeactivated() {
        return !Boolean.TRUE.equals(isSystemUser);
    }

    /**
     * Check if password change is forced
     * 
     * @return true if password change is forced
     */
    public boolean isPasswordChangeForced() {
        return Boolean.TRUE.equals(forcePasswordChange);
    }

    /**
     * Check if account should be locked based on failed attempts
     */
    public boolean shouldLockAccount(Integer maxFailedAttempts) {
        int threshold = (maxFailedAttempts != null) ? maxFailedAttempts : 3;
        return failedLoginAttempts >= threshold;
    }

    /**
     * Check if lockout period has expired
     */
    public boolean isLockoutExpired(Integer lockoutDurationMinutes) {
        if (accountLockedAt == null || lockoutDurationMinutes == null) {
            return false;
        }
        
        LocalDateTime lockoutExpiry = accountLockedAt.plusMinutes(lockoutDurationMinutes);
        return LocalDateTime.now().isAfter(lockoutExpiry);
    }

    /**
     * Increment failed login attempts
     */
    public void incrementFailedAttempts() {
        this.failedLoginAttempts++;
        this.lastFailedAttemptAt = LocalDateTime.now();
    }

    /**
     * Reset failed login attempts
     */
    @SuppressWarnings("PMD.NullAssignment")
    public void resetFailedAttempts() {
        this.failedLoginAttempts = 0;
        this.lastFailedAttemptAt = null;
        this.accountLockedAt = null;
    }

    /**
     * Lock account
     */
    public void lockAccount() {
        this.accountStatus = AccountStatus.LOCKED;
        this.accountLockedAt = LocalDateTime.now();
    }

    /**
     * Unlock account
     */
    @SuppressWarnings("PMD.NullAssignment")
    public void unlockAccount() {
        this.accountStatus = AccountStatus.ACTIVE;
        this.accountLockedAt = null;
        this.failedLoginAttempts = 0;
        this.lastFailedAttemptAt = null;
    }

    /**
     * Update last login
     */
    @SuppressWarnings("PMD.NullAssignment")
    public void updateLastLogin(String ipAddress) {
        this.lastLoginAt = LocalDateTime.now();
        this.lastLoginIp = ipAddress;
        this.failedLoginAttempts = 0;
        this.lastFailedAttemptAt = null;
        this.accountLockedAt = null;
    }

    /**
     * Check if user can login
     */
    public boolean canLogin() {
        return isActive() && !isLocked() && !isDisabled() && !isExpired();
    }

    /**
     * Get account status description
     */
    public String getAccountStatusDescription() {
        if (isLocked()) {
            return "Account locked due to multiple failed login attempts";
        } else if (isDisabled()) {
            return "Account has been disabled by administrator";
        } else if (isExpired()) {
            return "Account has expired";
        } else if (isPasswordChangeForced()) {
            return "Password change required";
        } else {
            return "Account is active";
        }
    }
} 