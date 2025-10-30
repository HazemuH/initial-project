package com.biomedilab.gateway.common.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

/**
 * High-Security Custom Authentication Entry Point
 * Implements NIST guidelines for authentication handling and security event management
 * Provides comprehensive authentication failure handling with audit logging
 * 
 * Security Features:
 * - Comprehensive authentication failure handling
 * - Security event logging
 * - Audit trail support
 * - Client information tracking
 * - Security incident response
 * - Compliance reporting
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class CustomAuthenticationEntryPoint implements AuthenticationEntryPoint {

    private final ObjectMapper objectMapper;

    /**
     * Handle authentication exception
     * Implements secure authentication failure handling with comprehensive logging
     * 
     * @param request the HTTP request
     * @param response the HTTP response
     * @param authException the authentication exception
     * @throws IOException if response writing fails
     * @throws ServletException if servlet processing fails
     */
    @Override
    public void commence(HttpServletRequest request, HttpServletResponse response,
                        AuthenticationException authException) throws IOException, ServletException {
        
        try {
            // Log security event
            logSecurityEvent(request, authException);
            
            // Set response headers
            response.setStatus(HttpStatus.UNAUTHORIZED.value());
            response.setContentType(MediaType.APPLICATION_JSON_VALUE);
            response.setCharacterEncoding("UTF-8");
            
            // Create error response
            Map<String, Object> errorDetails = createErrorResponse(request, authException);
            
            // Write response
            String jsonResponse = objectMapper.writeValueAsString(errorDetails);
            response.getWriter().write(jsonResponse);
            
        } catch (Exception e) {
            log.error("Error handling authentication exception", e);
            
            // Fallback to simple error response
            response.setStatus(HttpStatus.UNAUTHORIZED.value());
            response.setContentType(MediaType.TEXT_PLAIN_VALUE);
            response.getWriter().write("Authentication Required");
        }
    }

    /**
     * Log security event for audit trail
     * Implements comprehensive security event logging
     * 
     * @param request the HTTP request
     * @param authException the authentication exception
     */
    private void logSecurityEvent(HttpServletRequest request, AuthenticationException authException) {
        try {
            String clientIp = getClientIpAddress(request);
            String userAgent = request.getHeader("User-Agent");
            String requestUri = request.getRequestURI();
            String requestMethod = request.getMethod();
            String authorization = request.getHeader("Authorization");
            
            log.warn("AUTHENTICATION FAILURE - IP: {} | URI: {} | Method: {} | User-Agent: {} | Reason: {} | Auth: {}", 
                clientIp, requestUri, requestMethod, userAgent, authException.getMessage(), 
                authorization != null ? "Present" : "Missing");
            
            // Log additional security context
            log.debug("Security Context - Referer: {} | Origin: {} | X-Forwarded-For: {} | Content-Type: {}", 
                request.getHeader("Referer"),
                request.getHeader("Origin"),
                request.getHeader("X-Forwarded-For"),
                request.getHeader("Content-Type"));
            
        } catch (Exception e) {
            log.error("Error logging security event", e);
        }
    }

    /**
     * Create error response with security context
     * Implements secure error response creation
     * 
     * @param request the HTTP request
     * @param authException the authentication exception
     * @return error response map
     */
    private Map<String, Object> createErrorResponse(HttpServletRequest request, 
                                                  AuthenticationException authException) {
        Map<String, Object> errorResponse = new HashMap<>();
        
        // Basic error information
        errorResponse.put("error", "Authentication Required");
        errorResponse.put("message", "Valid authentication credentials are required to access this resource");
        errorResponse.put("status", HttpStatus.UNAUTHORIZED.value());
        errorResponse.put("timestamp", Instant.now().toString());
        
        // Security context (limited for security)
        errorResponse.put("path", request.getRequestURI());
        errorResponse.put("method", request.getMethod());
        errorResponse.put("correlation_id", generateCorrelationId());
        
        // Additional security information
        Map<String, Object> securityInfo = new HashMap<>();
        securityInfo.put("incident_type", "AUTHENTICATION_FAILURE");
        securityInfo.put("severity", "HIGH");
        securityInfo.put("requires_review", true);
        securityInfo.put("auth_header_present", request.getHeader("Authorization") != null);
        
        errorResponse.put("security_info", securityInfo);
        
        return errorResponse;
    }

    /**
     * Get client IP address from request
     * Implements secure client IP extraction
     * 
     * @param request the HTTP request
     * @return client IP address
     */
    private String getClientIpAddress(HttpServletRequest request) {
        String xForwardedFor = request.getHeader("X-Forwarded-For");
        if (xForwardedFor != null && !xForwardedFor.isEmpty() && !"unknown".equalsIgnoreCase(xForwardedFor)) {
            return xForwardedFor.split(",")[0].trim();
        }
        
        String xRealIp = request.getHeader("X-Real-IP");
        if (xRealIp != null && !xRealIp.isEmpty() && !"unknown".equalsIgnoreCase(xRealIp)) {
            return xRealIp;
        }
        
        return request.getRemoteAddr();
    }

    /**
     * Generate correlation ID for request tracking
     * Implements secure correlation ID generation
     * 
     * @return correlation ID
     */
    private String generateCorrelationId() {
        return "auth_" + System.currentTimeMillis() + "_" + 
               java.util.UUID.randomUUID().toString().substring(0, 8);
    }
} 