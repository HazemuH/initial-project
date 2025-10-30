package com.biomedilab.gateway.auth.service;

import com.biomedilab.gateway.auth.entity.User;

/**
 * Service interface for authentication operations
 */
public interface AuthService {
    
    /**
     * Get logged-in user with full details
     */
    User getLoggedInUser();
    
    /**
     * Get logged-in user without sensitive details
     */
    User getLoggedInUserWithoutAuthority();
    
    /**
     * Update user on authentication failure
     */
    void updateUserOnAuthenticationFailed(String username);
    
    /**
     * Update user on authentication success
     */
    void updateUserOnAuthenticationSuccess(String username);
} 