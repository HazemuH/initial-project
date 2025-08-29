package com.bmi.bot.gateway.auth.handler;

import com.bmi.bot.gateway.auth.service.AuthenticationService;
import com.bmi.bot.gateway.common.audit.AuditEventPublisher;
import com.bmi.bot.gateway.common.config.SecurityConfigHelper;
import com.bmi.bot.gateway.common.monitoring.SecurityMetrics;
import com.bmi.bot.gateway.common.security.ThreatDetectionService;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.authentication.AuthenticationFailureHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;

/**
 * Superadmin Authentication Failure Handler
 * Handles failed superadmin login with enhanced security
 * - Enhanced threat detection
 * - Security metrics tracking
 * - Domain validation failure tracking
 * - Enhanced audit logging
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class SuperadminFailureHandler implements AuthenticationFailureHandler {

    private final AuthenticationService authenticationService;
    private final AuditEventPublisher auditEventPublisher;
    private final ThreatDetectionService threatDetectionService;
    private final SecurityMetrics securityMetrics;

    @Override
    public void onAuthenticationFailure(HttpServletRequest request, 
                                     HttpServletResponse response, 
                                     AuthenticationException exception) throws IOException, ServletException {
        
        try {
            String username = request.getParameter("username");
            String clientIp = SecurityConfigHelper.getClientIpAddress(request);
            String clientDomain = getClientDomain(request);
            String errorMessage = getErrorMessage(exception);
            
            log.warn("Superadmin authentication failure for IP: {} - Domain: {} - User: {} - Error: {}", 
                clientIp, clientDomain, username, exception.getMessage());
            
            // Report to threat detection
            threatDetectionService.reportAuthenticationFailure(username, clientIp, "superadmin_failure");
            
            // Record metrics
            securityMetrics.recordAuthFailure(exception.getClass().getSimpleName());
            
            // Check for domain validation failure
            if (!SecurityConfigHelper.isValidDomain(clientDomain)) {
                log.error("Superadmin authentication attempt from unauthorized domain: {} - User: {} - IP: {}", 
                    clientDomain, username, clientIp);
                threatDetectionService.reportSuspiciousActivity(clientIp, "unauthorized_domain_access", 
                    java.util.Map.of("domain", clientDomain, "username", username, "userType", "SUPERADMIN"));
                errorMessage = "Authentication from unauthorized domain";
            }
            
            // Publish audit and security events
            auditEventPublisher.publishAudit("SUPERADMIN", "LOGIN_FAILURE", username, clientIp, clientDomain, exception.getMessage());
            auditEventPublisher.publishSecurityEvent("SUPERADMIN_LOGIN_FAILURE", username, clientIp, clientDomain, exception.getClass().getSimpleName());
            
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.setContentType("application/json");
            response.getWriter().write("{\"error\":\"" + errorMessage + "\",\"timestamp\":\"" + 
                java.time.Instant.now() + "\",\"userType\":\"SUPERADMIN\"}");
                
        } catch (Exception e) {
            log.error("Error in superadmin failure handler", e);
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            response.setContentType("application/json");
            response.getWriter().write("{\"error\":\"Internal server error\",\"timestamp\":\"" + 
                java.time.Instant.now() + "\"}");
        }
    }
    
    /**
     * Get client domain from request
     */
    private String getClientDomain(HttpServletRequest request) {
        String host = request.getHeader("Host");
        if (host != null && host.contains(":")) {
            return host.split(":")[0];
        }
        return host;
    }
    
    /**
     * Get user-friendly error message
     */
    private String getErrorMessage(AuthenticationException exception) {
        String message = exception.getMessage();
        if (message == null || message.isEmpty()) {
            return "Authentication failed";
        }
        
        // Sanitize error message to prevent information leakage
        if (message.toLowerCase().contains("bad credentials")) {
            return "Invalid username or password";
        } else if (message.toLowerCase().contains("account is locked")) {
            return "Account is locked due to multiple failed login attempts";
        } else if (message.toLowerCase().contains("account is disabled")) {
            return "Account is disabled. Please contact administrator";
        } else if (message.toLowerCase().contains("expired")) {
            return "Account has expired. Please contact administrator";
        }
        
        // Default generic message
        return "Authentication failed. Please try again or contact administrator";
    }
} 