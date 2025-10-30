package com.biomedilab.gateway.common.monitoring;

import com.biomedilab.gateway.common.security.ThreatDetectionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.security.authentication.event.AbstractAuthenticationFailureEvent;
import org.springframework.security.authentication.event.AuthenticationFailureBadCredentialsEvent;
import org.springframework.security.authentication.event.AuthenticationSuccessEvent;
import org.springframework.security.authorization.event.AuthorizationDeniedEvent;
import org.springframework.session.events.SessionDestroyedEvent;
import org.springframework.stereotype.Component;

/**
 * Security Event Listener for monitoring Spring Security events
 * Integrates with metrics and threat detection
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class SecurityEventListener {
    
    private final SecurityMetrics securityMetrics;
    private final ThreatDetectionService threatDetectionService;
    
    /**
     * Handle successful authentication
     */
    @EventListener
    public void onAuthenticationSuccess(AuthenticationSuccessEvent event) {
        String username = event.getAuthentication().getName();
        String userType = determineUserType(event.getAuthentication());
        
        log.info("Authentication success - User: {}, Type: {}", username, userType);
        
        securityMetrics.recordAuthSuccess(userType);
        securityMetrics.incrementActiveSessions();
    }
    
    /**
     * Handle authentication failure
     */
    @EventListener
    public void onAuthenticationFailure(AbstractAuthenticationFailureEvent event) {
        String username = event.getAuthentication().getName();
        String reason = event.getException().getClass().getSimpleName();
        
        log.warn("Authentication failure - User: {}, Reason: {}", username, reason);
        
        securityMetrics.recordAuthFailure(reason);
        
        // Report to threat detection if we can get IP
        if (event instanceof AuthenticationFailureBadCredentialsEvent) {
            // Extract IP from authentication details if available
            Object details = event.getAuthentication().getDetails();
            if (details != null && details.toString().contains("RemoteIpAddress")) {
                String ip = extractIpFromDetails(details.toString());
                threatDetectionService.reportAuthenticationFailure(username, ip, reason);
            }
        }
    }
    
    /**
     * Handle authorization denied events
     */
    @EventListener
    public void onAuthorizationDenied(AuthorizationDeniedEvent<?> event) {
        String username = event.getAuthentication() != null ? 
            event.getAuthentication().get().getName() : "anonymous";
        
        log.warn("Authorization denied - User: {}", username);
        
        securityMetrics.recordApiForbidden("unknown");
    }
    
    /**
     * Handle session destroyed events
     */
    @EventListener
    public void onSessionDestroyed(SessionDestroyedEvent event) {
        log.debug("Session destroyed - ID: {}", event.getSessionId());
        
        securityMetrics.decrementActiveSessions();
    }
    
    // TODO: InteractiveAuthenticationSuccessEvent and LogoutSuccessEvent are not available in Spring Security 6
    // These event handlers have been commented out until we find the equivalent events in Spring Security 6
    
//    /**
//     * Handle interactive authentication success
//     */
//    @EventListener
//    public void onInteractiveAuthenticationSuccess(InteractiveAuthenticationSuccessEvent event) {
//        String username = event.getAuthentication().getName();
//        
//        log.info("Interactive authentication success - User: {}", username);
//        
//        // This typically indicates a form login success
//        securityMetrics.recordAuthSuccess("interactive");
//    }
//    
//    /**
//     * Handle logout success
//     */
//    @EventListener
//    public void onLogoutSuccess(LogoutSuccessEvent event) {
//        String username = event.getAuthentication().getName();
//        
//        log.info("Logout success - User: {}", username);
//        
//        securityMetrics.decrementActiveSessions();
//    }
    
    /**
     * Handle threat detection events
     */
    @EventListener
    public void onSecurityThreat(ThreatDetectionService.SecurityThreatEvent event) {
        log.error("Security threat detected - Type: {}, Source: {}, Details: {}", 
            event.getType(), event.getSource(), event.getDetails());
        
        securityMetrics.recordThreatDetected(event.getType().toString());
        
        if (event.getType() == ThreatDetectionService.ThreatType.IP_BLOCKED) {
            securityMetrics.recordIpBlocked(event.getDetails());
        }
    }
    
    /**
     * Handle security alerts
     */
    @EventListener
    public void onSecurityAlert(ThreatDetectionService.SecurityAlertEvent event) {
        log.error("Security alert - Type: {}, Details: {}", 
            event.getAlertType(), event.getDetails());
        
        // Could integrate with external alerting systems here
        // For now, just log and update metrics
        securityMetrics.recordThreatDetected(event.getAlertType());
    }
    
    /**
     * Determine user type from authentication
     */
    private String determineUserType(Object authentication) {
        if (authentication == null) {
            return "unknown";
        }
        
        String authString = authentication.toString();
        if (authString.contains("SUPERADMIN")) {
            return "superadmin";
        } else if (authString.contains("ROLE_ADMIN")) {
            return "admin";
        } else if (authString.contains("ROLE_USER")) {
            return "user";
        } else if (authString.contains("ROLE_BIOMEDILAB")) {
            return "biomedilab";
        }
        
        return "regular";
    }
    
    /**
     * Extract IP address from authentication details
     */
    private String extractIpFromDetails(String details) {
        // Simple extraction, in production use a proper parser
        if (details.contains("RemoteIpAddress=")) {
            int start = details.indexOf("RemoteIpAddress=") + 16;
            int end = details.indexOf(",", start);
            if (end == -1) {
                end = details.indexOf("]", start);
            }
            if (end > start) {
                return details.substring(start, end).trim();
            }
        }
        return "unknown";
    }
} 