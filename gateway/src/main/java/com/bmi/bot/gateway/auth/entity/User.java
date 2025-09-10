package com.bmi.bot.gateway.auth.entity;

import com.bmi.bot.gateway.common.converter.EncryptedStringConverter;
import com.bmi.common.base.entity.BaseEntity;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.FetchType;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

/**
 * User entity for regular users (non-superadmin)
 * Manages LDAP-integrated user accounts
 */
@Entity
@Table(name = "users")
@EntityListeners(AuditingEntityListener.class)
@Getter
@Setter
public class User extends BaseEntity {

    private static final long serialVersionUID = 1L;

    public static final String CLASS_NAME = "USER";

    @Column(name = "username", nullable = false, length = 128)
    @NotBlank(message = "Username is required")
    @Size(min = 3, max = 128, message = "Username must be between 3 and 128 characters")
    private String username;

    @Column(name = "password", length = 255)
    @Size(max = 255, message = "Password must not exceed 255 characters")
    private String password;

    @Column(name = "email", length = 255)
    @Email(message = "Email must be valid")
    @Size(max = 255, message = "Email must not exceed 255 characters")
    private String email;

    @Column(name = "full_name", length = 255)
    @Size(max = 255, message = "Full name must not exceed 255 characters")
    private String fullName;

    @Column(name = "department", length = 128)
    @Size(max = 128, message = "Department must not exceed 128 characters")
    private String department;

    @Column(name = "employee_id", length = 64)
    @Size(max = 64, message = "Employee ID must not exceed 64 characters")
    private String employeeId;

    @Column(name = "user_type", nullable = false, length = 32)
    @NotBlank(message = "User type is required")
    @Size(max = 32, message = "User type must not exceed 32 characters")
    private String userType = "REGULAR_USER";

    @Column(name = "ldap_dn", length = 512)
    @Size(max = 512, message = "LDAP DN must not exceed 512 characters")
    private String ldapDn;

    @Column(name = "is_active", nullable = false)
    private Boolean isActive = true;

    @Column(name = "is_locked", nullable = false)
    private Boolean isLocked = false;

    @Column(name = "failed_attempts", nullable = false)
    private Integer failedAttempts = 0;

    @Column(name = "last_failed_attempt")
    private LocalDateTime lastFailedAttempt;

    @Column(name = "last_successful_login")
    private LocalDateTime lastSuccessfulLogin;

    @Column(name = "last_activity")
    private LocalDateTime lastActivity;

    @Column(name = "last_login_at")
    private LocalDateTime lastLoginAt;
    
    @Column(name = "last_login_ip", length = 45)
    private String lastLoginIp;
    
    @Column(name = "failed_attempts_at")
    private LocalDateTime failedAttemptsAt;
    
    @Column(name = "account_locked_at")
    private LocalDateTime accountLockedAt;

    @Column(name = "phone_number", length = 20)
    @Convert(converter = EncryptedStringConverter.class)
    private String phoneNumber;

    @Column(name = "supervisor_user_id", length = 64)
    private String supervisorUserId;

    @Column(name = "alternate_supervisor_user_id", length = 64)
    private String alternateSupervisorUserId;

    // Relationships
    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private Set<UserRole> userRoles = new HashSet<>();

    // Business logic methods
    public void incrementFailedAttempts() {
        this.failedAttempts++;
        this.lastFailedAttempt = LocalDateTime.now();
        this.failedAttemptsAt = LocalDateTime.now();
    }

    @SuppressWarnings("PMD.NullAssignment")
    public void resetFailedAttempts() {
        this.failedAttempts = 0;
        this.lastFailedAttempt = null;
        this.failedAttemptsAt = null;
    }

    public void recordSuccessfulLogin() {
        this.lastSuccessfulLogin = LocalDateTime.now();
        this.lastActivity = LocalDateTime.now();
        resetFailedAttempts();
    }

    public void updateLastActivity() {
        this.lastActivity = LocalDateTime.now();
    }

    public void updateLastLogin(String ipAddress) {
        this.lastLoginAt = LocalDateTime.now();
        this.lastLoginIp = ipAddress;
        this.lastActivity = LocalDateTime.now();
        resetFailedAttempts();
    }

    public void lockAccount() {
        this.isLocked = true;
        this.accountLockedAt = LocalDateTime.now();
    }

    @SuppressWarnings("PMD.NullAssignment")
    public void unlockAccount() {
        this.isLocked = false;
        this.accountLockedAt = null;
        resetFailedAttempts();
    }

    public boolean isAccountLocked() {
        return this.isLocked || !this.isActive;
    }

    public boolean isSuperadmin() {
        return "SUPERADMIN".equals(this.userType);
    }

    public boolean isRegularUser() {
        return "REGULAR_USER".equals(this.userType);
    }

    public boolean isBotUser() {
        return "BOT_USER".equals(this.userType);
    }

    public LocalDateTime getLastFailedAttemptAt() {
        return this.failedAttemptsAt != null ? this.failedAttemptsAt : this.lastFailedAttempt;
    }
} 