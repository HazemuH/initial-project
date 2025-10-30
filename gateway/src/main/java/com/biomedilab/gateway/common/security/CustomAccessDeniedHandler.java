package com.biomedilab.gateway.common.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * High-Security Custom Access Denied Handler
 * Implements NIST guidelines for access control and security event handling
 * Provides comprehensive access denied handling with audit logging
 * 
 * Security Features:
 * - Comprehensive access denied handling
 * - Security event logging
 * - Audit trail support
 * - Client information tracking
 * - Security incident response
 * - Compliance reporting
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class CustomAccessDeniedHandler implements AccessDeniedHandler {

    private final ObjectMapper objectMapper;

    /**
     * Handle access denied exception
     * Implements secure access denied handling with comprehensive logging
     * 
     * @param request the HTTP request
     * @param response the HTTP response
     * @param accessDeniedException the access denied exception
     * @throws IOException if response writing fails
     * @throws ServletException if servlet processing fails
     */
    @Override
    public void handle(HttpServletRequest request, HttpServletResponse response,
                      AccessDeniedException accessDeniedException) throws IOException, ServletException {
        
        try {
            // Log security event
            logSecurityEvent(request, accessDeniedException);
            
            // Set response headers
            response.setStatus(HttpStatus.FORBIDDEN.value());
            response.setContentType(MediaType.APPLICATION_JSON_VALUE);
            response.setCharacterEncoding("UTF-8");
            
            // Create error response
            Map<String, Object> errorDetails = createErrorResponse(request, accessDeniedException);
            
            // Write response
            String jsonResponse = objectMapper.writeValueAsString(errorDetails);
            response.getWriter().write(jsonResponse);
            
        } catch (Exception e) {
            log.error("Error handling access denied exception", e);
            
            // Fallback to simple error response
            response.setStatus(HttpStatus.FORBIDDEN.value());
            response.setContentType(MediaType.TEXT_PLAIN_VALUE);
            response.getWriter().write("Access Denied");
        }
    }

    /**
     * Log security event for audit trail
     * Implements comprehensive security event logging
     * 
     * @param request the HTTP request
     * @param accessDeniedException the access denied exception
     */
    private void logSecurityEvent(HttpServletRequest request, AccessDeniedException accessDeniedException) {
        try {
            String clientIp = getClientIpAddress(request);
            String userAgent = request.getHeader("User-Agent");
            String username = getCurrentUsername(request);
            String requestUri = request.getRequestURI();
            String requestMethod = request.getMethod();
            
            log.warn("ACCESS DENIED - User: {} | IP: {} | URI: {} | Method: {} | User-Agent: {} | Reason: {}", 
                username, clientIp, requestUri, requestMethod, userAgent, accessDeniedException.getMessage());
            
            // Log additional security context
            log.debug("Security Context - Referer: {} | Origin: {} | X-Forwarded-For: {}", 
                request.getHeader("Referer"),
                request.getHeader("Origin"),
                request.getHeader("X-Forwarded-For"));
            
        } catch (Exception e) {
            log.error("Error logging security event", e);
        }
    }

    /**
     * Create error response with security context
     * Implements secure error response creation
     * 
     * @param request the HTTP request
     * @param accessDeniedException the access denied exception
     * @return error response map
     */
    private Map<String, Object> createErrorResponse(HttpServletRequest request, 
                                                  AccessDeniedException accessDeniedException) {
        Map<String, Object> errorResponse = new HashMap<>();
        
        // Basic error information
        errorResponse.put("error", "Access Denied");
        errorResponse.put("message", "You do not have permission to access this resource");
        errorResponse.put("status", HttpStatus.FORBIDDEN.value());
        errorResponse.put("timestamp", Instant.now().toString());
        
        // Security context (limited for security)
        errorResponse.put("path", request.getRequestURI());
        errorResponse.put("method", request.getMethod());
        errorResponse.put("correlation_id", generateCorrelationId());
        
        // Additional security information
        Map<String, Object> securityInfo = new HashMap<>();
        securityInfo.put("incident_type", "ACCESS_DENIED");
        securityInfo.put("severity", "MEDIUM");
        securityInfo.put("requires_review", true);
        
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
     * Get current username from security context
     * Implements secure username extraction
     * 
     * @param request the HTTP request
     * @return current username or "anonymous"
     */
    private String getCurrentUsername(HttpServletRequest request) {
        try {
            if (request.getUserPrincipal() != null) {
                return request.getUserPrincipal().getName();
            }
        } catch (Exception e) {
            log.debug("Error extracting username from request", e);
        }
        return "anonymous";
    }

    /**
     * Generate correlation ID for request tracking
     * Implements secure correlation ID generation
     * 
     * @return correlation ID
     */
    private String generateCorrelationId() {
        return "acc_" + System.currentTimeMillis() + "_" + 
               UUID.randomUUID().toString().substring(0, 8);
    }
} 