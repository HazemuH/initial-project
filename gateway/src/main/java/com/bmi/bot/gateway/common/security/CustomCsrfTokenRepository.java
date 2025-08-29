package com.bmi.bot.gateway.common.security;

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
 * Custom CSRF Token Repository
 * Provides enhanced CSRF protection with custom token generation
 * Implements secure token storage and validation
 */
@Slf4j
@Component
public class CustomCsrfTokenRepository implements CsrfTokenRepository {

    private static final String CSRF_HEADER_NAME = "X-CSRF-TOKEN";
    private static final String CSRF_PARAMETER_NAME = "_csrf";
    private static final String CSRF_ATTRIBUTE_NAME = "org.springframework.security.web.csrf.CsrfToken";
    private static final int TOKEN_LENGTH = 32;
    
    private final SecureRandom secureRandom = new SecureRandom();

    @Override
    public CsrfToken generateToken(HttpServletRequest request) {
        try {
            // Generate cryptographically secure random token
            byte[] tokenBytes = new byte[TOKEN_LENGTH];
            secureRandom.nextBytes(tokenBytes);
            String token = Base64.getUrlEncoder().withoutPadding().encodeToString(tokenBytes);
            
            log.debug("Generated CSRF token for request: {}", request.getRequestURI());
            
            return new DefaultCsrfToken(CSRF_HEADER_NAME, CSRF_PARAMETER_NAME, token);
            
        } catch (Exception e) {
            log.error("Failed to generate CSRF token, using fallback", e);
            return generateFallbackToken();
        }
    }

    @Override
    public void saveToken(CsrfToken token, HttpServletRequest request, HttpServletResponse response) {
        if (token == null) {
            // Remove token from session if null
            request.getSession().removeAttribute(CSRF_ATTRIBUTE_NAME);
            log.debug("Removed CSRF token from session");
        } else {
            // Save token to session
            request.getSession().setAttribute(CSRF_ATTRIBUTE_NAME, token);
            log.debug("Saved CSRF token to session for request: {}", request.getRequestURI());
            
            // Set token in response header for AJAX requests
            response.setHeader(CSRF_HEADER_NAME, token.getToken());
        }
    }

    @Override
    public CsrfToken loadToken(HttpServletRequest request) {
        try {
            CsrfToken token = (CsrfToken) request.getSession().getAttribute(CSRF_ATTRIBUTE_NAME);
            
            if (token != null) {
                log.debug("Loaded CSRF token from session for request: {}", request.getRequestURI());
            } else {
                log.debug("No CSRF token found in session for request: {}", request.getRequestURI());
            }
            
            return token;
            
        } catch (Exception e) {
            log.error("Failed to load CSRF token from session", e);
            return null;
        }
    }

    /**
     * Validate CSRF token from request
     * 
     * @param request HTTP request
     * @return true if token is valid
     */
    public boolean validateToken(HttpServletRequest request) {
        try {
            CsrfToken sessionToken = loadToken(request);
            if (sessionToken == null) {
                log.warn("No CSRF token found in session for request: {}", request.getRequestURI());
                return false;
            }

            // Get token from request (header or parameter)
            String requestToken = getTokenFromRequest(request);
            if (requestToken == null) {
                log.warn("No CSRF token found in request for URI: {}", request.getRequestURI());
                return false;
            }

            // Compare tokens
            boolean isValid = sessionToken.getToken().equals(requestToken);
            
            if (isValid) {
                log.debug("CSRF token validation successful for request: {}", request.getRequestURI());
            } else {
                log.warn("CSRF token validation failed for request: {}", request.getRequestURI());
            }
            
            return isValid;
            
        } catch (Exception e) {
            log.error("Error validating CSRF token", e);
            return false;
        }
    }

    /**
     * Get CSRF token from request
     * 
     * @param request HTTP request
     * @return CSRF token or null if not found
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
     * 
     * @return fallback CSRF token
     */
    private CsrfToken generateFallbackToken() {
        try {
            // Use UUID as fallback
            String token = java.util.UUID.randomUUID().toString().replace("-", "");
            log.debug("Generated fallback CSRF token");
            return new DefaultCsrfToken(CSRF_HEADER_NAME, CSRF_PARAMETER_NAME, token);
            
        } catch (Exception e) {
            log.error("Failed to generate fallback CSRF token", e);
            // Last resort - timestamp based
            String token = "FALLBACK_" + System.currentTimeMillis();
            return new DefaultCsrfToken(CSRF_HEADER_NAME, CSRF_PARAMETER_NAME, token);
        }
    }

    /**
     * Refresh CSRF token
     * 
     * @param request HTTP request
     * @return new CSRF token
     */
    public CsrfToken refreshToken(HttpServletRequest request) {
        try {
            // Generate new token
            CsrfToken newToken = generateToken(request);
            
            // Save to session
            saveToken(newToken, request, null);
            
            log.debug("Refreshed CSRF token for request: {}", request.getRequestURI());
            return newToken;
            
        } catch (Exception e) {
            log.error("Failed to refresh CSRF token", e);
            return null;
        }
    }

    /**
     * Check if request requires CSRF protection
     * 
     * @param request HTTP request
     * @return true if CSRF protection is required
     */
    public boolean requiresCsrfProtection(HttpServletRequest request) {
        String method = request.getMethod();
        String uri = request.getRequestURI();
        
        // GET, HEAD, OPTIONS, TRACE don't need CSRF protection
        if ("GET".equals(method) || "HEAD".equals(method) || 
            "OPTIONS".equals(method) || "TRACE".equals(method)) {
            return false;
        }
        
        // Skip CSRF for certain endpoints
        if (uri.startsWith("/api/v1/auth/login") || 
            uri.startsWith("/api/v1/auth/register") ||
            uri.startsWith("/actuator/health")) {
            return false;
        }
        
        return true;
    }
} 