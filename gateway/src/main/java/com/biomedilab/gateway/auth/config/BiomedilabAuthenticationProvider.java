package com.biomedilab.gateway.auth.config;

import com.biomedilab.gateway.auth.entity.SecurityPolicy;
import com.biomedilab.gateway.auth.entity.User;
import com.biomedilab.gateway.auth.repository.SecurityPolicyRepository;
import com.biomedilab.gateway.auth.repository.UserRepository;
import com.biomedilab.common.constant.SecurityConstants;
import com.biomedilab.common.exception.UserAccountException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.beans.factory.annotation.Qualifier;

import jakarta.annotation.PostConstruct;
import java.time.LocalDateTime;

@Slf4j
@Component
@RequiredArgsConstructor
public class BiomedilabAuthenticationProvider extends DaoAuthenticationProvider {

    private final UserRepository userRepository;
    private final SecurityPolicyRepository securityPolicyRepository;
    @Qualifier("customUserDetailsService")
    private final UserDetailsService userDetailsService;
    private final PasswordEncoder passwordEncoder;

    @PostConstruct
    void initProvider() {
        setUserDetailsService(userDetailsService);
        setPasswordEncoder(passwordEncoder);
    }
    
    @Override
    protected void additionalAuthenticationChecks(
            UserDetails userDetails,
            UsernamePasswordAuthenticationToken authentication
    ) throws AuthenticationException {
        
        try {
            // Check if user password is not set
            if (StringUtils.isBlank(userDetails.getPassword())) {
                log.warn("Authentication failed: User password is not set for username: {}", userDetails.getUsername());
                throw new UserAccountException.UserPasswordIsNotSetException(userDetails.getUsername());
            }
            
            // Check if user account is locked or disabled
            userRepository.findByUsername(userDetails.getUsername())
                .ifPresent(this::validateUserAccountStatus);
            
            // Call parent authentication checks (password validation, etc.)
            super.additionalAuthenticationChecks(userDetails, authentication);
            
        } catch (AuthenticationException e) {
            // Re-throw authentication exceptions
            throw e;
        } catch (Exception e) {
            // Log unexpected errors and throw generic authentication exception
            log.error("Unexpected error during authentication for user: {}", userDetails.getUsername(), e);
            throw new UserAccountException.UserAccountDisabledException(userDetails.getUsername());
        }
    }

    /**
     * Validate user account status before authentication
     * Uses security policies for configurable security settings
     * 
     * @param user user entity to validate
     * @throws AuthenticationException if account status is invalid
     */
    private void validateUserAccountStatus(User user) throws AuthenticationException {
        // Get the applicable security policy
        SecurityPolicy securityPolicy = getApplicableSecurityPolicy(user);
        
        // Check if account is locked
        if (Boolean.TRUE.equals(user.getIsLocked())) {
            log.warn("Authentication failed: User account is locked for username: {}", user.getUsername());
            throw new UserAccountException.UserAccountLockedException(user.getUsername());
        }
        
        // Check if account is disabled
        if (!Boolean.TRUE.equals(user.getIsActive())) {
            log.warn("Authentication failed: User account is disabled for username: {}", user.getUsername());
            throw new UserAccountException.UserAccountDisabledException(user.getUsername());
        }
        
        // Check if account has exceeded maximum failed attempts
        if (user.getFailedAttempts() != null && 
            user.getFailedAttempts() >= securityPolicy.getMaxFailedAttempts()) {
            
            // Check if lockout period has expired
            if (user.getLastFailedAttempt() != null) {
                LocalDateTime lockoutExpiry = user.getLastFailedAttempt()
                    .plusMinutes(securityPolicy.getAccountLockoutDurationMinutes());
                
                if (LocalDateTime.now().isBefore(lockoutExpiry)) {
                    log.warn("Authentication failed: User account is temporarily locked for username: {} (lockout expires at: {})", 
                        user.getUsername(), lockoutExpiry);
                    throw new UserAccountException.UserAccountLockedException(user.getUsername());
                } else {
                    // Reset failed attempts after lockout period
                    user.setFailedAttempts(0);
                    user.setIsLocked(false);
                    userRepository.save(user);
                    log.info("Reset failed attempts for user: {} after lockout period", user.getUsername());
                }
            }
        }
        
        // Check if account has been idle for too long
        if (user.getLastActivity() != null) {
            LocalDateTime idleThreshold = user.getLastActivity()
                .plusMinutes(securityPolicy.getMinIdleTimeMinutes());
            
            if (LocalDateTime.now().isAfter(idleThreshold)) {
                log.info("User account idle threshold exceeded for username: {} (idle threshold: {} minutes)", 
                    user.getUsername(), securityPolicy.getMinIdleTimeMinutes());
                // Note: This doesn't block login, but could trigger additional security measures
            }
        }
    }
    
    /**
     * Get the applicable security policy for a user
     * Currently returns the default policy, but could be extended to support user-specific policies
     * 
     * @param user user entity
     * @return applicable security policy
     */
    private SecurityPolicy getApplicableSecurityPolicy(User user) {
        try {
            return securityPolicyRepository.findDefaultPolicy()
                .orElseGet(this::getFallbackSecurityPolicy);
        } catch (Exception e) {
            log.warn("Failed to retrieve security policy for user: {}, using fallback", user.getUsername(), e);
            return getFallbackSecurityPolicy();
        }
    }
    
    /**
     * Get fallback security policy with default values
     * Used when security policies are not available
     * 
     * @return fallback security policy
     */
    private SecurityPolicy getFallbackSecurityPolicy() {
        SecurityPolicy fallbackPolicy = new SecurityPolicy();
        fallbackPolicy.setMaxFailedAttempts(SecurityConstants.DEFAULT_MAX_FAILED_ATTEMPTS);
        fallbackPolicy.setMinIdleTimeMinutes(SecurityConstants.DEFAULT_MIN_IDLE_TIME_MINUTES);
        fallbackPolicy.setAccountLockoutDurationMinutes(SecurityConstants.DEFAULT_ACCOUNT_LOCKOUT_DURATION_MINUTES);
        fallbackPolicy.setPasswordExpiryDays(SecurityConstants.DEFAULT_PASSWORD_EXPIRY_DAYS);
        fallbackPolicy.setSessionTimeoutMinutes(SecurityConstants.DEFAULT_SESSION_TIMEOUT_MINUTES);
        fallbackPolicy.setRefreshTokenValidityDays(SecurityConstants.DEFAULT_REFRESH_TOKEN_VALIDITY_DAYS);
        fallbackPolicy.setAccessTokenValidityMinutes(SecurityConstants.DEFAULT_ACCESS_TOKEN_VALIDITY_MINUTES);
        return fallbackPolicy;
    }
} 