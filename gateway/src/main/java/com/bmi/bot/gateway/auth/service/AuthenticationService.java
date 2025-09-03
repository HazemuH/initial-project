package com.bmi.bot.gateway.auth.service;

import com.bmi.bot.gateway.auth.dto.AccountValidationResult;
import com.bmi.bot.gateway.auth.dto.AuthenticationResult;
import com.bmi.bot.gateway.auth.dto.PasswordResetResult;
import com.bmi.bot.gateway.auth.entity.SecurityPolicy;
import com.bmi.bot.gateway.auth.entity.SuperadminUser;
import org.springframework.http.ResponseEntity;

/**
 * Authentication Service Interface
 * Handles authentication for both superadmin and regular users
 */
public interface AuthenticationService {

    /**
     * Authenticate superadmin user
     * 
     * @param username username to authenticate
     * @param password password to validate
     * @param clientIp client IP address for audit logging
     * @return authentication result with JWT tokens
     */
    AuthenticationResult authenticateSuperadmin(String username, String password, String clientIp);

    /**
     * Authenticate regular user via LDAP
     * 
     * @param username username to authenticate
     * @param password password to validate
     * @param clientIp client IP address for audit logging
     * @return authentication result with JWT tokens
     */
    AuthenticationResult authenticateRegularUser(String username, String password, String clientIp);

    /**
     * Authenticate user (determines type automatically)
     * 
     * @param username username to authenticate
     * @param password password to validate
     * @param clientIp client IP address for audit logging
     * @return authentication result with JWT tokens
     */
    AuthenticationResult authenticateUser(String username, String password, String clientIp);

    /**
     * Refresh access token using refresh token
     */
    AuthenticationResult refreshAccessToken(String refreshToken);

    /**
     * Logout current user by blacklisting token
     */
    void logout(String token, String username);

    /**
     * Change superadmin password
     * 
     * @param username username to change password for
     * @param currentPassword current password
     * @param newPassword new password
     * @param changedBy user who initiated the change
     * @return success/failure response
     */
    void changeSuperadminPassword(String username, String currentPassword, String newPassword, String changedBy);

    /**
     * Reset user password (admin only)
     * 
     * @param username username to reset password for
     * @param resetBy user who initiated the reset
     * @return password reset result
     */
    PasswordResetResult resetUserPassword(String username, String resetBy);

    /**
     * Unlock superadmin account
     * 
     * @param username username to unlock
     * @param unlockedBy user who unlocked the account
     * @return success/failure response
     */
    void unlockSuperadminAccount(String username, String unlockedBy);

    /**
     * Get security policy for user type
     * 
     * @param isSuperadmin true if superadmin, false if regular user
     * @return security policy
     */
    SecurityPolicy getSecurityPolicy(boolean isSuperadmin);

    /**
     * Validate superadmin account status
     * 
     * @param superadmin superadmin user to validate
     * @return account validation result
     */
    AccountValidationResult validateSuperadminAccount(SuperadminUser superadmin);

    /**
     * Check if user is superadmin
     * 
     * @param username username to check
     * @return true if superadmin user
     */
    boolean isSuperadminUser(String username);

    /**
     * Issue tokens post successful form login (no password in this flow).
     * @param username authenticated principal
     * @param clientIp client IP
     * @return AuthenticationResult with access and refresh tokens
     */
    AuthenticationResult postLoginIssueTokens(String username, String clientIp);
} 