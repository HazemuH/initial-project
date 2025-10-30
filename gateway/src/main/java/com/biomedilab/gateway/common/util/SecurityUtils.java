package com.biomedilab.gateway.common.util;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import jakarta.servlet.http.HttpServletRequest;
import java.util.Optional;

@Slf4j
@Component
public class SecurityUtils {

    private static String jwtSubjectPrefix = "";

    @Value("${jwt.subject-prefix:}")
    public void setJwtSubjectPrefix(String prefix) {
        jwtSubjectPrefix = prefix == null ? "" : prefix;
    }

    /**
     * Get current authenticated username
     */
    public static String getCurrentUsername() {
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            if (authentication != null && authentication.isAuthenticated()) {
                Object principal = authentication.getPrincipal();
                if (principal instanceof UserDetails) {
                    return ((UserDetails) principal).getUsername();
                } else if (principal instanceof String) {
                    return (String) principal;
                } else if (principal instanceof Jwt) {
                    Jwt jwt = (Jwt) principal;
                    return extractUsernameFromJwt(jwt);
                } else if (authentication instanceof JwtAuthenticationToken) {
                    JwtAuthenticationToken token = (JwtAuthenticationToken) authentication;
                    Jwt jwt = token.getToken();
                    if (jwt != null) {
                        return extractUsernameFromJwt(jwt);
                    }
                }
            }
            return null;
        } catch (Exception e) {
            log.warn("Failed to get current username", e);
            return null;
        }
    }

    private static String normalizeSubject(String subject) {
        if (subject == null || subject.isBlank()) {
            return null;
        }
        if (jwtSubjectPrefix != null && !jwtSubjectPrefix.isEmpty() && subject.startsWith(jwtSubjectPrefix)) {
            return subject.substring(jwtSubjectPrefix.length());
        }
        return subject;
    }

    private static String extractUsernameFromJwt(Jwt jwt) {
        try {
            Object uname = jwt.getClaims().get("username");
            if (uname != null) {
                String asString = String.valueOf(uname);
                if (!asString.isBlank()) {
                    return asString;
                }
            }
            return normalizeSubject(jwt.getSubject());
        } catch (Exception e) {
            return normalizeSubject(jwt != null ? jwt.getSubject() : null);
        }
    }

    /**
     * Get current authenticated user details
     */
    public static Optional<UserDetails> getCurrentUserDetails() {
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            if (authentication != null && authentication.isAuthenticated()) {
                Object principal = authentication.getPrincipal();
                if (principal instanceof UserDetails) {
                    return Optional.of((UserDetails) principal);
                }
            }
            return Optional.empty();
        } catch (Exception e) {
            log.warn("Failed to get current user details", e);
            return Optional.empty();
        }
    }

    /**
     * Get current authentication object
     */
    public static Optional<Authentication> getCurrentAuthentication() {
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            return Optional.ofNullable(authentication);
        } catch (Exception e) {
            log.warn("Failed to get current authentication", e);
            return Optional.empty();
        }
    }

    /**
     * Check if user is authenticated
     */
    public static boolean isAuthenticated() {
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            return authentication != null && authentication.isAuthenticated();
        } catch (Exception e) {
            log.warn("Failed to check authentication status", e);
            return false;
        }
    }

    /**
     * Check if user has specific role
     */
    public static boolean hasRole(String role) {
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            return authentication != null && 
                   authentication.getAuthorities().stream()
                       .anyMatch(authority -> authority.getAuthority().equals("ROLE_" + role));
        } catch (Exception e) {
            log.warn("Failed to check role: {}", role, e);
            return false;
        }
    }

    /**
     * Check if user has any of the specified roles
     */
    public static boolean hasAnyRole(String... roles) {
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            if (authentication == null) {
                return false;
            }
            
            for (String role : roles) {
                if (hasRole(role)) {
                    return true;
                }
            }
            return false;
        } catch (Exception e) {
            log.warn("Failed to check roles", e);
            return false;
        }
    }

    /**
     * Get client IP address from request
     */
    public static String getClientIpAddress() {
        try {
            ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            if (attributes != null) {
                HttpServletRequest request = attributes.getRequest();
                return getClientIpAddress(request);
            }
            return "unknown";
        } catch (Exception e) {
            log.warn("Failed to get client IP address", e);
            return "unknown";
        }
    }

    /**
     * Get client IP address from HttpServletRequest
     */
    public static String getClientIpAddress(HttpServletRequest request) {
        try {
            if (request == null) {
                return "unknown";
            }

            // Check for X-Forwarded-For header (for proxy/load balancer)
            String xForwardedFor = request.getHeader("X-Forwarded-For");
            if (xForwardedFor != null && !xForwardedFor.isEmpty() && !"unknown".equalsIgnoreCase(xForwardedFor)) {
                return xForwardedFor.split(",")[0].trim();
            }

            // Check other common headers
            String[] headers = {
                "X-Real-IP",
                "Proxy-Client-IP",
                "WL-Proxy-Client-IP",
                "HTTP_CLIENT_IP",
                "HTTP_X_FORWARDED_FOR"
            };

            for (String header : headers) {
                String ip = request.getHeader(header);
                if (ip != null && !ip.isEmpty() && !"unknown".equalsIgnoreCase(ip)) {
                    return ip;
                }
            }

            return request.getRemoteAddr();
        } catch (Exception e) {
            log.warn("Failed to extract client IP address", e);
            return "unknown";
        }
    }
} 