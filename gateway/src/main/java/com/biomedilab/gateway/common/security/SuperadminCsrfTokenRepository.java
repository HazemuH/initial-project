package com.biomedilab.gateway.common.security;

import lombok.extern.slf4j.Slf4j;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.security.web.csrf.CsrfTokenRepository;
import org.springframework.security.web.csrf.DefaultCsrfToken;
import org.springframework.stereotype.Component;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.security.SecureRandom;
import java.util.Base64;

/**
 * Enhanced CSRF Token Repository for Superadmin
 * Provides stronger CSRF protection with enhanced token generation
 * - 256-bit tokens (vs 128-bit for regular users)
 * - Enhanced validation
 * - Superadmin-specific security
 */
@Slf4j
@Component
public class SuperadminCsrfTokenRepository implements CsrfTokenRepository {

    private static final String CSRF_HEADER_NAME = "X-CSRF-TOKEN";
    private static final String CSRF_PARAMETER_NAME = "_csrf";
    private static final String CSRF_ATTRIBUTE_NAME = "org.springframework.security.web.csrf.CsrfToken";
    private static final int TOKEN_LENGTH = 32; // 256-bit token
    
    private final SecureRandom secureRandom = new SecureRandom();

    @Override
    public CsrfToken generateToken(HttpServletRequest request) {
        try {
            // Generate cryptographically secure random token (256-bit)
            byte[] tokenBytes = new byte[TOKEN_LENGTH];
            secureRandom.nextBytes(tokenBytes);
            String token = Base64.getUrlEncoder().withoutPadding().encodeToString(tokenBytes);
            
            log.debug("Generated enhanced CSRF token for superadmin request: {}", request.getRequestURI());
            
            return new DefaultCsrfToken(CSRF_HEADER_NAME, CSRF_PARAMETER_NAME, token);
            
        } catch (Exception e) {
            log.error("Failed to generate enhanced CSRF token for superadmin, using fallback", e);
            return generateFallbackToken();
        }
    }

    @Override
    public void saveToken(CsrfToken token, HttpServletRequest request, HttpServletResponse response) {
        if (token == null) {
            // Remove token from session if null
            request.getSession().removeAttribute(CSRF_ATTRIBUTE_NAME);
            log.debug("Removed enhanced CSRF token from superadmin session");
        } else {
            // Save token to session
            request.getSession().setAttribute(CSRF_ATTRIBUTE_NAME, token);
            log.debug("Saved enhanced CSRF token to superadmin session for request: {}", request.getRequestURI());
            
            // Set token in response header for AJAX requests
            response.setHeader(CSRF_HEADER_NAME, token.getToken());
        }
    }

    @Override
    public CsrfToken loadToken(HttpServletRequest request) {
        try {
            CsrfToken token = (CsrfToken) request.getSession().getAttribute(CSRF_ATTRIBUTE_NAME);
            
            if (token != null) {
                log.debug("Loaded enhanced CSRF token from superadmin session for request: {}", request.getRequestURI());
            } else {
                log.debug("No enhanced CSRF token found in superadmin session for request: {}", request.getRequestURI());
            }
            
            return token;
            
        } catch (Exception e) {
            log.error("Failed to load enhanced CSRF token from superadmin session", e);
            return null;
        }
    }

    /**
     * Validate enhanced CSRF token from request
     */
    public boolean validateToken(HttpServletRequest request) {
        try {
            CsrfToken sessionToken = loadToken(request);
            if (sessionToken == null) {
                log.warn("No enhanced CSRF token found in superadmin session for request: {}", request.getRequestURI());
                return false;
            }

            // Get token from request (header or parameter)
            String requestToken = getTokenFromRequest(request);
            if (requestToken == null) {
                log.warn("No enhanced CSRF token found in superadmin request for URI: {}", request.getRequestURI());
                return false;
            }

            // Compare tokens
            boolean isValid = sessionToken.getToken().equals(requestToken);
            
            if (isValid) {
                log.debug("Enhanced CSRF token validation successful for superadmin request: {}", request.getRequestURI());
            } else {
                log.warn("Enhanced CSRF token validation failed for superadmin request: {}", request.getRequestURI());
            }
            
            return isValid;
            
        } catch (Exception e) {
            log.error("Error validating enhanced CSRF token for superadmin", e);
            return false;
        }
    }

    /**
     * Get CSRF token from request
     */
    private String getTokenFromRequest(HttpServletRequest request) {
        // Try header first
        String headerToken = request.getHeader(CSRF_HEADER_NAME);
        if (headerToken != null && !headerToken.isEmpty()) {
            return headerToken;
        }

        // Try parameter
        String paramToken = request.getParameter(CSRF_PARAMETER_NAME);
        if (paramToken != null && !paramToken.isEmpty()) {
            return paramToken;
        }

        return null;
    }

    /**
     * Generate fallback CSRF token
     */
    private CsrfToken generateFallbackToken() {
        try {
            // Use UUID as fallback for superadmin
            String token = java.util.UUID.randomUUID().toString().replace("-", "") + 
                         java.util.UUID.randomUUID().toString().replace("-", "");
            log.debug("Generated fallback enhanced CSRF token for superadmin");
            return new DefaultCsrfToken(CSRF_HEADER_NAME, CSRF_PARAMETER_NAME, token);
            
        } catch (Exception e) {
            log.error("Failed to generate fallback enhanced CSRF token for superadmin", e);
            // Last resort - timestamp based with enhanced security
            String token = "SUPERADMIN_FALLBACK_" + System.currentTimeMillis() + "_" + 
                         java.util.UUID.randomUUID().toString().substring(0, 8);
            return new DefaultCsrfToken(CSRF_HEADER_NAME, CSRF_PARAMETER_NAME, token);
        }
    }

    /**
     * Refresh enhanced CSRF token
     */
    public CsrfToken refreshToken(HttpServletRequest request) {
        try {
            // Generate new enhanced token
            CsrfToken newToken = generateToken(request);
            
            // Save to session
            saveToken(newToken, request, null);
            
            log.debug("Refreshed enhanced CSRF token for superadmin request: {}", request.getRequestURI());
            return newToken;
            
        } catch (Exception e) {
            log.error("Failed to refresh enhanced CSRF token for superadmin", e);
            return null;
        }
    }

    /**
     * Check if request requires enhanced CSRF protection
     */
    public boolean requiresCsrfProtection(HttpServletRequest request) {
        String method = request.getMethod();
        String uri = request.getRequestURI();
        
        // GET, HEAD, OPTIONS, TRACE don't need CSRF protection
        if ("GET".equals(method) || "HEAD".equals(method) || 
            "OPTIONS".equals(method) || "TRACE".equals(method)) {
            return false;
        }
        
        // Skip CSRF for certain superadmin endpoints
        if (uri.startsWith("/api/v1/auth/superadmin/login") || 
            uri.startsWith("/actuator/health")) {
            return false;
        }
        
        return true;
    }
} 