package com.bmi.bot.gateway.common.security;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.security.SecureRandom;
import java.util.Base64;

/**
 * Custom Session ID Generator
 * Provides cryptographically secure session IDs with custom prefix
 * for enhanced security through obscurity
 */
@Slf4j
@Component
public class CustomSessionIdGenerator {

    private static final String SESSION_PREFIX = "MAYAPADA_";
    private static final int SESSION_ID_LENGTH = 32;
    private static final SecureRandom SECURE_RANDOM = new SecureRandom();

    /**
     * Generate a new cryptographically secure session ID
     * 
     * @return generated session ID with custom prefix
     */
    public String generateSessionId() {
        try {
            byte[] randomBytes = new byte[SESSION_ID_LENGTH];
            SECURE_RANDOM.nextBytes(randomBytes);
            
            String randomPart = Base64.getUrlEncoder().withoutPadding().encodeToString(randomBytes);
            String sessionId = SESSION_PREFIX + randomPart;
            
            log.debug("Generated custom session ID with prefix: {}", SESSION_PREFIX);
            return sessionId;
            
        } catch (Exception e) {
            log.error("Error generating custom session ID", e);
            // Fallback to timestamp-based ID if secure generation fails
            return SESSION_PREFIX + "FALLBACK_" + System.currentTimeMillis();
        }
    }

    /**
     * Validate if a session ID has the correct format
     * 
     * @param sessionId session ID to validate
     * @return true if session ID is valid
     */
    public boolean isValidSessionId(String sessionId) {
        if (sessionId == null || sessionId.trim().isEmpty()) {
            return false;
        }
        
        return sessionId.startsWith(SESSION_PREFIX) && 
               sessionId.length() > SESSION_PREFIX.length() &&
               sessionId.length() <= SESSION_PREFIX.length() + SESSION_ID_LENGTH + 10; // Allow some flexibility
    }

    /**
     * Extract the random part from a session ID
     * 
     * @param sessionId session ID to extract from
     * @return random part without prefix, or null if invalid
     */
    public String extractRandomPart(String sessionId) {
        if (!isValidSessionId(sessionId)) {
            return null;
        }
        
        return sessionId.substring(SESSION_PREFIX.length());
    }
} 