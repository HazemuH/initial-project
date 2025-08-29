package com.bmi.bot.gateway.auth.service.impl;

import com.bmi.bot.gateway.auth.entity.SecurityPolicy;
import com.bmi.bot.gateway.auth.entity.SuperadminUser;
import com.bmi.bot.gateway.auth.repository.SecurityPolicyRepository;
import com.bmi.bot.gateway.auth.repository.SuperadminUserRepository;
import com.bmi.bot.gateway.auth.service.AuthenticationService;
import com.bmi.bot.gateway.auth.service.JwtService;
import com.bmi.bot.gateway.auth.service.LdapService;
import com.bmi.bot.gateway.auth.dto.AuthenticationResult;
import com.bmi.bot.gateway.auth.dto.AccountValidationResult;
import com.bmi.bot.gateway.auth.dto.PasswordResetResult;
import com.bmi.bot.gateway.common.monitoring.SecurityMetrics;
import com.bmi.bot.gateway.common.security.ThreatDetectionService;
import com.bmi.common.web.wrapper.ApiResponse;
import com.bmi.common.exception.UserAccountException;
import io.micrometer.core.instrument.Timer;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import com.bmi.bot.gateway.auth.entity.User;
import com.bmi.bot.gateway.auth.repository.UserRepository;

/**
 * Authentication Service Implementation
 * Handles authentication for both superadmin and regular users
 * Implements different authentication flows based on user type
 * Integrated with threat detection and monitoring
 */
@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class AuthenticationServiceImpl implements AuthenticationService {

    private final SuperadminUserRepository superadminUserRepository;
    private final SecurityPolicyRepository securityPolicyRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final LdapService ldapService;
    private final ThreatDetectionService threatDetectionService;
    private final SecurityMetrics securityMetrics;
    private final UserRepository userRepository;

    @Override
    public ApiResponse<AuthenticationResult> refreshAccessToken(String refreshToken) {
        try {
            if (!jwtService.validateRefreshToken(refreshToken)) {
                return ApiResponse.error("Invalid refresh token");
            }
            String username = jwtService.extractUsername(refreshToken);
            String userType = jwtService.extractUserType(refreshToken);
            String newAccess = jwtService.generateAccessToken(username, userType, "0.0.0.0");
            AuthenticationResult result = AuthenticationResult.builder()
                .accessToken(newAccess)
                .refreshToken(refreshToken)
                .tokenType("Bearer")
                .username(username)
                .userType(userType)
                .build();
            return ApiResponse.success(result, "Token refreshed");
        } catch (Exception e) {
            log.error("Error refreshing access token", e);
            return ApiResponse.error("Failed to refresh token");
        }
    }

    @Override
    public ApiResponse<Void> logout(String token, String username) {
        try {
            if (token != null && !token.isBlank()) {
                jwtService.blacklistToken(token);
            }
            return ApiResponse.success("Logged out");
        } catch (Exception e) {
            log.error("Error during logout for user {}", username, e);
            return ApiResponse.error("Failed to logout");
        }
    }

    @Override
    public ApiResponse<AuthenticationResult> authenticateSuperadmin(String username, String password, String clientIp) {
        Timer.Sample timer = securityMetrics.startAuthTimer();
        
        try {
            log.info("Authenticating superadmin user: {} from IP: {}", username, clientIp);

            // Check if IP is blocked
            if (threatDetectionService.isIpBlocked(clientIp)) {
                log.warn("Blocked IP attempted superadmin login: {} for user: {}", clientIp, username);
                securityMetrics.recordAuthBlocked("ip_blocked");
                return ApiResponse.error("Access denied");
            }

            // Find superadmin user
            SuperadminUser superadmin = superadminUserRepository.findByUsername(username)
                .orElseThrow(() -> new UserAccountException.UserNotFoundException("Superadmin user not found: " + username));

            // Get superadmin security policy
            SecurityPolicy policy = getSecurityPolicy(true);
            
            // Validate account status before authentication
            AccountValidationResult validation = validateSuperadminAccount(superadmin);
            if (!validation.isValid()) {
                log.warn("Superadmin account validation failed for user: {} - Reason: {}", username, validation.getReason());
                threatDetectionService.reportAuthenticationFailure(username, clientIp, "account_validation_failed");
                securityMetrics.recordAuthFailure("account_invalid");
                return ApiResponse.error(validation.getReason());
            }

            // Check if account is locked
            if (validation.isAccountLocked()) {
                log.warn("Superadmin account is locked for user: {} - Lockout expires at: {}", 
                    username, validation.getLockoutExpiresAt());
                securityMetrics.recordAuthFailure("account_locked");
                return ApiResponse.error("Account is locked due to multiple failed login attempts. Please contact administrator.");
            }

            // Validate password
            if (!passwordEncoder.matches(password, superadmin.getPasswordHash())) {
                handleSuperadminFailedLogin(superadmin, policy, clientIp);
                threatDetectionService.reportAuthenticationFailure(username, clientIp, "invalid_credentials");
                securityMetrics.recordAuthFailure("bad_credentials");
                return ApiResponse.error("Invalid username or password");
            }

            // Check if password change is forced
            if (superadmin.isPasswordChangeForced()) {
                log.info("Superadmin password change is forced for user: {}", username);
                securityMetrics.recordAuthFailure("password_change_required");
                return ApiResponse.error("Password change is required. Please contact administrator.");
            }

            // Successful authentication
            handleSuperadminSuccessfulLogin(superadmin, clientIp);
            
            // Generate JWT tokens
            String accessToken = jwtService.generateAccessToken(superadmin);
            String refreshToken = jwtService.generateRefreshToken(superadmin);
            
            // Record metrics
            securityMetrics.recordAuthSuccess("superadmin");
            securityMetrics.recordJwtIssued("access");
            securityMetrics.recordJwtIssued("refresh");
            
            LocalDateTime now = LocalDateTime.now();
            LocalDateTime expiresAt = now.plusMinutes(policy.getSuperadminSessionTimeoutMinutes());

            AuthenticationResult result = new AuthenticationResult(
                accessToken, refreshToken, "Bearer", 
                policy.getSuperadminSessionTimeoutMinutes() * 60L,
                superadmin.getUsername(), "SUPERADMIN", now, expiresAt
            );

            log.info("Superadmin authentication successful for user: {} from IP: {}", username, clientIp);
            return ApiResponse.success(result);

        } catch (Exception e) {
            log.error("Error authenticating superadmin user: {} from IP: {}", username, clientIp, e);
            threatDetectionService.reportSuspiciousActivity(clientIp, "superadmin_auth_error", 
                java.util.Map.of("username", username, "error", e.getClass().getSimpleName()));
            securityMetrics.recordAuthFailure("error");
            return ApiResponse.error("Authentication failed. Please try again or contact administrator.");
        } finally {
            securityMetrics.recordAuthDuration(timer);
        }
    }

    @Override
    public ApiResponse<AuthenticationResult> authenticateRegularUser(String username, String password, String clientIp) {
        Timer.Sample timer = securityMetrics.startAuthTimer();
        
        try {
            log.info("Authenticating regular user: {} from IP: {}", username, clientIp);

            // Check if IP is blocked
            if (threatDetectionService.isIpBlocked(clientIp)) {
                log.warn("Blocked IP attempted regular user login: {} for user: {}", clientIp, username);
                securityMetrics.recordAuthBlocked("ip_blocked");
                return ApiResponse.error("Access denied");
            }

            // Get regular user security policy
            SecurityPolicy policy = getSecurityPolicy(false);

            // First check if user exists in database
            Optional<User> userOpt = userRepository.findByUsername(username);
            if (!userOpt.isPresent()) {
                log.warn("Regular user not found in database: {}", username);
                threatDetectionService.reportAuthenticationFailure(username, clientIp, "user_not_found");
                securityMetrics.recordAuthFailure("user_not_found");
                return ApiResponse.error("Invalid username or password");
            }

            User user = userOpt.get();
            
            // Check if account is active
            if (!user.getIsActive()) {
                log.warn("Inactive regular user attempted login: {}", username);
                threatDetectionService.reportAuthenticationFailure(username, clientIp, "account_inactive");
                securityMetrics.recordAuthFailure("account_inactive");
                return ApiResponse.error("Account is inactive");
            }

            // Check if account is locked
            if (user.getIsLocked()) {
                log.warn("Locked regular user attempted login: {}", username);
                threatDetectionService.reportAuthenticationFailure(username, clientIp, "account_locked");
                securityMetrics.recordAuthFailure("account_locked");
                return ApiResponse.error("Account is locked");
            }

            // Check failed attempts
            if (user.getFailedAttempts() != null && user.getFailedAttempts() >= policy.getMaxFailedAttempts()) {
                handleAccountLockout(user, policy, clientIp);
                return ApiResponse.error("Account is temporarily locked due to too many failed attempts");
            }

            // Authenticate against LDAP
            LdapService.LdapAuthenticationResult ldapResult = ldapService.authenticateUser(username, password, clientIp);
            
            if (!ldapResult.isSuccess()) {
                log.warn("LDAP authentication failed for user: {} - Reason: {}", username, ldapResult.getMessage());
                handleRegularUserFailedLogin(user, clientIp);
                threatDetectionService.reportAuthenticationFailure(username, clientIp, "ldap_auth_failed");
                securityMetrics.recordAuthFailure("ldap_failure");
                return ApiResponse.error(ldapResult.getMessage());
            }

            // LDAP authentication successful, reset failed attempts
            handleRegularUserSuccessfulLogin(user, clientIp);

            // Generate JWT tokens with configurable expiry from security policy
            String accessToken = jwtService.generateAccessToken(username, "REGULAR_USER", clientIp);
            String refreshToken = jwtService.generateRefreshToken(username, "REGULAR_USER", clientIp);
            
            // Record metrics
            securityMetrics.recordAuthSuccess("regular");
            securityMetrics.recordJwtIssued("access");
            securityMetrics.recordJwtIssued("refresh");
            
            LocalDateTime now = LocalDateTime.now();
            LocalDateTime accessTokenExpiresAt = now.plusMinutes(policy.getAccessTokenValidityMinutes());
            
            AuthenticationResult result = new AuthenticationResult(
                accessToken, refreshToken, "Bearer", 
                policy.getAccessTokenValidityMinutes() * 60L,  // Convert minutes to seconds
                username, "REGULAR_USER", now, accessTokenExpiresAt
            );

            log.info("Regular user authentication successful for user: {} from IP: {}", username, clientIp);
            return ApiResponse.success(result);

        } catch (Exception e) {
            log.error("Error authenticating regular user: {} from IP: {}", username, clientIp, e);
            threatDetectionService.reportSuspiciousActivity(clientIp, "regular_auth_error", 
                java.util.Map.of("username", username, "error", e.getClass().getSimpleName()));
            securityMetrics.recordAuthFailure("error");
            return ApiResponse.error("Authentication failed. Please try again or contact administrator.");
        } finally {
            securityMetrics.recordAuthDuration(timer);
        }
    }

    @Override
    public ApiResponse<AuthenticationResult> authenticateUser(String username, String password, String clientIp) {
        try {
            log.info("Authenticating user: {} from IP: {}", username, clientIp);

            // Check if user is superadmin
            if (isSuperadminUser(username)) {
                log.debug("User {} is superadmin, using superadmin authentication", username);
                return authenticateSuperadmin(username, password, clientIp);
            } else {
                log.debug("User {} is regular user, using LDAP authentication", username);
                return authenticateRegularUser(username, password, clientIp);
            }

        } catch (Exception e) {
            log.error("Error determining user type for authentication: {} from IP: {}", username, clientIp, e);
            return ApiResponse.error("Authentication failed. Please try again or contact administrator.");
        }
    }

    @Override
    public ApiResponse<Void> changeSuperadminPassword(String username, String currentPassword, String newPassword, String changedBy) {
        try {
            log.info("Changing superadmin password for user: {} by: {}", username, changedBy);

            // Find superadmin user
            SuperadminUser superadmin = superadminUserRepository.findByUsername(username)
                .orElseThrow(() -> new UserAccountException.UserNotFoundException("Superadmin user not found: " + username));

            // Validate current password
            if (!passwordEncoder.matches(currentPassword, superadmin.getPasswordHash())) {
                log.warn("Invalid current password for superadmin user: {}", username);
                return ApiResponse.error("Current password is incorrect");
            }

            // Validate new password
            SecurityPolicy policy = getSecurityPolicy(true);
            if (newPassword.length() < policy.getPasswordMinLength()) {
                log.warn("New password too short for superadmin user: {} - Required: {}, Provided: {}", 
                    username, policy.getPasswordMinLength(), newPassword.length());
                return ApiResponse.error("Password must be at least " + policy.getPasswordMinLength() + " characters long");
            }

            // Hash new password
            String newPasswordHash = passwordEncoder.encode(newPassword);
            
            // Update password
            LocalDateTime now = LocalDateTime.now();
            superadminUserRepository.updatePassword(username, newPasswordHash, now, false);
            
            log.info("Superadmin password changed successfully for user: {} by: {}", username, changedBy);
            return ApiResponse.success(null);

        } catch (Exception e) {
            log.error("Error changing superadmin password for user: {}", username, e);
            return ApiResponse.error("Failed to change password. Please try again or contact administrator.");
        }
    }

    @Override
    public ApiResponse<PasswordResetResult> resetUserPassword(String username, String resetBy) {
        try {
            log.info("Resetting password for user: {} by: {}", username, resetBy);

            // Check if user exists in LDAP
            if (!ldapService.userExists(username)) {
                log.warn("User not found in LDAP: {}", username);
                return ApiResponse.error("User not found in LDAP");
            }

            // Generate a temporary password and force password change on next login (placeholder implementation)
            // For production, integrate with LDAP password reset policy and notify user via secure channel
            
            log.info("Password reset initiated for user: {} by: {}", username, resetBy);
            return ApiResponse.success(new PasswordResetResult(
                username, 
                "TEMP_PASSWORD_" + System.currentTimeMillis(), 
                LocalDateTime.now().plusHours(24),
                resetBy
            ));

        } catch (Exception e) {
            log.error("Error resetting password for user: {}", username, e);
            return ApiResponse.error("Failed to reset password. Please try again or contact administrator.");
        }
    }

    @Override
    public ApiResponse<Void> unlockSuperadminAccount(String username, String unlockedBy) {
        try {
            log.info("Unlocking superadmin account for user: {} by: {}", username, unlockedBy);

            // Find superadmin user
            SuperadminUser superadmin = superadminUserRepository.findByUsername(username)
                .orElseThrow(() -> new UserAccountException.UserNotFoundException("Superadmin user not found: " + username));

            // Check if account is actually locked
            if (!superadmin.isLocked()) {
                log.warn("Superadmin account is not locked for user: {}", username);
                return ApiResponse.error("Account is not locked");
            }

            // Unlock account
            superadminUserRepository.unlockUserAccount(username);
            
            log.info("Superadmin account unlocked successfully for user: {} by: {}", username, unlockedBy);
            return ApiResponse.success(null);

        } catch (Exception e) {
            log.error("Error unlocking superadmin account for user: {}", username, e);
            return ApiResponse.error("Failed to unlock account. Please try again or contact administrator.");
        }
    }

    @Override
    public SecurityPolicy getSecurityPolicy(boolean isSuperadmin) {
        try {
            // Get the default security policy
            List<SecurityPolicy> policies = securityPolicyRepository.findByActiveTrue();
            if (policies.isEmpty()) {
                log.warn("No active security policy found, using default values");
                return createDefaultSecurityPolicy();
            }
            
            // Return the first active policy (assuming single policy for now)
            SecurityPolicy policy = policies.get(0);
            log.debug("Retrieved security policy: {} for user type: {}", 
                policy.getPolicyName(), isSuperadmin ? "SUPERADMIN" : "REGULAR_USER");
            
            return policy;

        } catch (Exception e) {
            log.error("Error retrieving security policy for user type: {}", isSuperadmin ? "SUPERADMIN" : "REGULAR_USER", e);
            return createDefaultSecurityPolicy();
        }
    }

    @Override
    public AccountValidationResult validateSuperadminAccount(SuperadminUser superadmin) {
        try {
            // Check if account is active
            if (!superadmin.isActive()) {
                return new AccountValidationResult(false, "Account is not active", 
                    superadmin.getAccountStatus().name(), false, false, false, null);
            }

            // Check if account is disabled
            if (superadmin.isDisabled()) {
                return new AccountValidationResult(false, "Account has been disabled", 
                    superadmin.getAccountStatus().name(), false, false, false, null);
            }

            // Check if account is expired
            if (superadmin.isExpired()) {
                return new AccountValidationResult(false, "Account has expired", 
                    superadmin.getAccountStatus().name(), false, false, false, null);
            }

            // Check if account is locked
            if (superadmin.isLocked()) {
                SecurityPolicy policy = getSecurityPolicy(true);
                LocalDateTime lockoutExpiry = superadmin.getAccountLockedAt()
                    .plusMinutes(policy.getAccountLockoutMinutes());
                
                return new AccountValidationResult(false, "Account is locked due to multiple failed login attempts", 
                    superadmin.getAccountStatus().name(), false, false, true, lockoutExpiry);
            }

            // Check if password change is forced
            if (superadmin.isPasswordChangeForced()) {
                return new AccountValidationResult(false, "Password change is required", 
                    superadmin.getAccountStatus().name(), false, true, false, null);
            }

            // Account is valid
            return new AccountValidationResult(true, "Account is valid", 
                superadmin.getAccountStatus().name(), false, false, false, null);

        } catch (Exception e) {
            log.error("Error validating superadmin account: {}", superadmin.getUsername(), e);
            return new AccountValidationResult(false, "Error validating account", "ERROR", false, false, false, null);
        }
    }

    @Override
    public boolean isSuperadminUser(String username) {
        try {
            return superadminUserRepository.existsByUsername(username);
        } catch (Exception e) {
            log.error("Error checking if user is superadmin: {}", username, e);
            return false;
        }
    }

    // ========== PRIVATE HELPER METHODS ==========

    /**
     * Handle superadmin failed login
     */
    private void handleSuperadminFailedLogin(SuperadminUser superadmin, SecurityPolicy policy, String clientIp) {
        try {
            // Increment failed attempts
            superadmin.incrementFailedAttempts();
            
            // Check if account should be locked
            if (superadmin.shouldLockAccount(policy.getSuperadminMaxFailedAttempts())) {
                superadmin.lockAccount();
                log.warn("Superadmin account locked for user: {} due to {} failed attempts", 
                    superadmin.getUsername(), superadmin.getFailedLoginAttempts());
            }
            
            // Update database
            superadminUserRepository.updateFailedLoginAttempts(
                superadmin.getUsername(), 
                superadmin.getFailedLoginAttempts(), 
                superadmin.getLastFailedAttemptAt()
            );
            
            if (superadmin.isLocked()) {
                superadminUserRepository.lockUserAccount(
                    superadmin.getUsername(), 
                    superadmin.getAccountLockedAt()
                );
            }
            
            log.warn("Superadmin failed login for user: {} from IP: {} - Failed attempts: {}", 
                superadmin.getUsername(), clientIp, superadmin.getFailedLoginAttempts());
                
        } catch (Exception e) {
            log.error("Error handling superadmin failed login for user: {}", superadmin.getUsername(), e);
        }
    }

    /**
     * Handle superadmin successful login
     */
    private void handleSuperadminSuccessfulLogin(SuperadminUser superadmin, String clientIp) {
        try {
            // Update last login information
            superadmin.updateLastLogin(clientIp);
            superadminUserRepository.updateLastLogin(
                superadmin.getUsername(), 
                superadmin.getLastLoginAt(), 
                superadmin.getLastLoginIp()
            );
            
            log.info("Superadmin successful login for user: {} from IP: {}", 
                superadmin.getUsername(), clientIp);
                
        } catch (Exception e) {
            log.error("Error handling superadmin successful login for user: {}", superadmin.getUsername(), e);
        }
    }

    /**
     * Handle regular user failed login
     */
    private void handleRegularUserFailedLogin(User user, String clientIp) {
        try {
            // Increment failed attempts
            user.incrementFailedAttempts();
            
            // Update database
            userRepository.updateFailedLoginAttempts(
                user.getUsername(), 
                user.getFailedAttempts(), 
                user.getLastFailedAttemptAt()
            );
            
            log.warn("Regular user failed login for user: {} from IP: {} - Failed attempts: {}", 
                user.getUsername(), clientIp, user.getFailedAttempts());
                
        } catch (Exception e) {
            log.error("Error handling regular user failed login for user: {}", user.getUsername(), e);
        }
    }

    /**
     * Handle regular user successful login
     */
    private void handleRegularUserSuccessfulLogin(User user, String clientIp) {
        try {
            // Reset failed attempts
            user.resetFailedAttempts();
            
            // Update last login information
            user.updateLastLogin(clientIp);
            userRepository.updateLastLogin(
                user.getUsername(), 
                user.getLastLoginAt(), 
                user.getLastLoginIp()
            );
            
            log.info("Regular user successful login for user: {} from IP: {}", 
                user.getUsername(), clientIp);
                
        } catch (Exception e) {
            log.error("Error handling regular user successful login for user: {}", user.getUsername(), e);
        }
    }

    /**
     * Handle account lockout
     */
    private void handleAccountLockout(User user, SecurityPolicy policy, String clientIp) {
        try {
            // Lock the account
            user.lockAccount();
            userRepository.lockUserAccount(
                user.getUsername(), 
                user.getAccountLockedAt()
            );

            // Update failed attempts to 0 after lockout
            user.resetFailedAttempts();
            userRepository.updateFailedLoginAttempts(
                user.getUsername(), 
                0, // Reset failed attempts
                null // Clear last failed attempt time
            );

            log.warn("Account locked for user: {} due to {} failed attempts. Lockout expires at: {}", 
                user.getUsername(), user.getFailedAttempts(), user.getAccountLockedAt().plusMinutes(policy.getAccountLockoutDurationMinutes()));
        } catch (Exception e) {
            log.error("Error handling account lockout for user: {}", user.getUsername(), e);
        }
    }

    /**
     * Create default security policy
     */
    private SecurityPolicy createDefaultSecurityPolicy() {
        SecurityPolicy policy = new SecurityPolicy();
        policy.setPolicyName("DEFAULT_POLICY");
        policy.setPolicyDescription("Default security policy");
        policy.setMaxFailedAttempts(5);
        policy.setSessionTimeoutMinutes(15);
        policy.setAccessTokenValidityMinutes(15);
        policy.setRefreshTokenValidityDays(14);
        policy.setMinIdleActivityMinutes(15);
        policy.setPasswordMinLength(8);
        policy.setPasswordExpiryDays(90);
        policy.setAccountLockoutMinutes(30);
        policy.setSuperadminMaxFailedAttempts(3);
        policy.setSuperadminSessionTimeoutMinutes(60);
        policy.setLdapConnectionTimeoutMs(5000);
        policy.setLdapReadTimeoutMs(10000);
        policy.setEnableForgotPassword(false);
        policy.setEnableUserPasswordChange(false);
        policy.setEnableAdminPasswordReset(true);
        policy.setActive(true);
        
        return policy;
    }
} 