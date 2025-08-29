package com.bmi.bot.gateway.auth.handler;

import com.bmi.bot.gateway.auth.service.AuthenticationService;
import com.bmi.bot.gateway.common.audit.AuditEventPublisher;
import com.bmi.bot.gateway.common.config.SecurityConfigHelper;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;

/**
 * Superadmin Authentication Success Handler
 * Handles successful superadmin login with enhanced security
 * - Domain validation
 * - Enhanced audit logging
 * - Superadmin-specific session management
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class SuperadminSuccessHandler implements AuthenticationSuccessHandler {

    private final AuthenticationService authenticationService;
    private final AuditEventPublisher auditEventPublisher;

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, 
                                     HttpServletResponse response, 
                                     Authentication authentication) throws IOException, ServletException {
        
        try {
            String username = authentication.getName();
            String clientIp = SecurityConfigHelper.getClientIpAddress(request);
            String clientDomain = getClientDomain(request);
            
            log.info("Superadmin authentication successful for user: {} from IP: {} domain: {}", 
                username, clientIp, clientDomain);
            
            // Validate domain for superadmin security
            if (!SecurityConfigHelper.isValidDomain(clientDomain)) {
                log.warn("Superadmin authentication from unauthorized domain: {} - User: {} - IP: {}", 
                    clientDomain, username, clientIp);
                response.setStatus(HttpServletResponse.SC_FORBIDDEN);
                response.setContentType("application/json");
                response.getWriter().write("{\"error\":\"Authentication from unauthorized domain\",\"timestamp\":\"" + 
                    java.time.Instant.now() + "\"}");
                return;
            }
            
            // Publish audit event
            auditEventPublisher.publishAudit("SUPERADMIN", "LOGIN_SUCCESS", username, clientIp, clientDomain, null);
            
            // Save security context and forward to /me endpoint
            request.getSession().setAttribute("SPRING_SECURITY_CONTEXT", authentication);
            request.getSession().setAttribute("USER_TYPE", "SUPERADMIN");
            request.getSession().setAttribute("CLIENT_IP", clientIp);
            request.getSession().setAttribute("CLIENT_DOMAIN", clientDomain);
            
            // Forward to superadmin-specific /me endpoint
            request.getRequestDispatcher("/api/v1/auth/superadmin/me").forward(request, response);
            
        } catch (Exception e) {
            log.error("Error in superadmin success handler for user: {}", authentication.getName(), e);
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
} 