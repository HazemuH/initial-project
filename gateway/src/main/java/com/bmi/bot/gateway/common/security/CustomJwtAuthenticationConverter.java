package com.bmi.bot.gateway.common.security;

import lombok.extern.slf4j.Slf4j;
import org.springframework.core.convert.converter.Converter;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;

/**
 * High-Security Custom JWT Authentication Converter
 * Implements NIST guidelines for JWT token authentication
 * Provides secure JWT token conversion with custom claims
 * 
 * Security Features:
 * - Secure JWT token validation
 * - Custom claims extraction
 * - Role and permission mapping
 * - Security context validation
 * - Audit trail support
 */
@Slf4j
@Component
public class CustomJwtAuthenticationConverter implements Converter<Jwt, AbstractAuthenticationToken> {

    private final JwtGrantedAuthoritiesConverter jwtGrantedAuthoritiesConverter;

    public CustomJwtAuthenticationConverter() {
        this.jwtGrantedAuthoritiesConverter = new JwtGrantedAuthoritiesConverter();
        this.jwtGrantedAuthoritiesConverter.setAuthoritiesClaimName("permissions");
        this.jwtGrantedAuthoritiesConverter.setAuthorityPrefix("");
    }

    /**
     * Convert JWT token to authentication token
     * Implements Converter interface for JWT authentication
     * 
     * @param jwt the JWT token
     * @return JwtAuthenticationToken with custom authorities
     */
    @Override
    public AbstractAuthenticationToken convert(Jwt jwt) {
        // Validate JWT claims first
        if (!validateJwtClaims(jwt)) {
            log.warn("JWT token validation failed for subject: {}", jwt.getSubject());
            return null;
        }
        
        Collection<GrantedAuthority> authorities = extractAuthorities(jwt);
        JwtAuthenticationToken token = new JwtAuthenticationToken(jwt, authorities);
        
        log.debug("JWT conversion complete - Principal: {}, Authorities count: {}, Authenticated: {}", 
            jwt.getSubject(), authorities.size(), token.isAuthenticated());
        return token;
    }

    /**
     * Extract authorities from JWT token
     * Implements secure authority extraction with custom claims support
     * 
     * @param jwt the JWT token
     * @return collection of granted authorities
     */
    protected Collection<GrantedAuthority> extractAuthorities(Jwt jwt) {
        try {
            Collection<GrantedAuthority> authorities = new ArrayList<>(jwtGrantedAuthoritiesConverter.convert(jwt));
            
            // Extract custom claims for additional authorities
            Collection<GrantedAuthority> customAuthorities = extractCustomAuthorities(jwt);
            
            // Combine authorities
            authorities.addAll(customAuthorities);
            
            log.debug("Extracted {} authorities from JWT token for user: {}", 
                authorities.size(), extractUsername(jwt));
            
            return authorities;
            
        } catch (Exception e) {
            log.error("Error extracting authorities from JWT token", e);
            return List.of();
        }
    }

    /**
     * Extract custom authorities from JWT claims
     * Implements secure custom claims extraction
     * 
     * @param jwt the JWT token
     * @return collection of custom granted authorities
     */
    private Collection<GrantedAuthority> extractCustomAuthorities(Jwt jwt) {
        try {
            // Extract roles from JWT claims
            @SuppressWarnings("unchecked")
            List<String> roles = (List<String>) jwt.getClaim("roles");
            
            if (roles != null && !roles.isEmpty()) {
                return roles.stream()
                    .map(role -> new SimpleGrantedAuthority("ROLE_" + role.toUpperCase()))
                    .collect(Collectors.toList());
            }

            // Fallback: map userType to a role to avoid empty authorities
            String userType = jwt.getClaim("userType");
            if (userType != null && userType.equalsIgnoreCase("SUPERADMIN")) {
                return List.of(new SimpleGrantedAuthority("ROLE_SUPERADMIN"));
            }
            return List.of(new SimpleGrantedAuthority("ROLE_USER"));
            
        } catch (Exception e) {
            log.warn("Error extracting custom authorities from JWT claims", e);
            return List.of(new SimpleGrantedAuthority("ROLE_USER"));
        }
    }

    /**
     * Extract username from JWT claims
     * Implements secure username extraction
     * 
     * @param jwt the JWT token
     * @return username from JWT claims
     */
    private String extractUsername(Jwt jwt) {
        try {
            String username = jwt.getClaim("username");
            if (username != null && !username.isEmpty()) {
                return username;
            }
            
            // Fallback to subject claim
            return jwt.getSubject();
            
        } catch (Exception e) {
            log.warn("Error extracting username from JWT claims", e);
            return jwt.getSubject();
        }
    }

    /**
     * Validate JWT token claims
     * Implements secure JWT token validation
     * 
     * @param jwt the JWT token
     * @return true if token is valid
     */
    public boolean validateJwtClaims(Jwt jwt) {
        try {
            // Check required claims
            if (jwt.getSubject() == null || jwt.getSubject().isEmpty()) {
                log.warn("JWT token missing subject claim");
                return false;
            }
            
            // Check user status claims (optional - only validate if present)
            Boolean isActive = jwt.getClaim("is_active");
            if (isActive != null && !isActive) {
                log.warn("JWT token for inactive user: {}", jwt.getSubject());
                return false;
            }
            
            Boolean isLocked = jwt.getClaim("is_locked");
            if (isLocked != null && isLocked) {
                log.warn("JWT token for locked user: {}", jwt.getSubject());
                return false;
            }
            
            // Check token metadata
            String tokenType = jwt.getClaim("tokenType");
            if (!"ACCESS".equals(tokenType)) {
                log.warn("JWT token missing or invalid tokenType claim: {}", tokenType);
                return false;
            }
            
            return true;
            
        } catch (Exception e) {
            log.error("Error validating JWT token claims", e);
            return false;
        }
    }
} 