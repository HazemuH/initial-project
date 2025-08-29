package com.bmi.bot.gateway.common.security;

import com.bmi.bot.gateway.auth.entity.User;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * High-Security Custom Token Enhancer
 * Implements NIST guidelines for JWT token enhancement
 * Provides additional claims and security information in JWT tokens
 * 
 * Security Features:
 * - Custom claims for user identification
 * - Role and permission information
 * - Security context information
 * - Audit trail support
 * - Token validation enhancement
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class CustomTokenEnhancer {

    private final JwtEncoder jwtEncoder;

    /**
     * Generate enhanced JWT token for user
     * Implements secure JWT token generation with custom claims
     * 
     * @param user the user entity
     * @param authorities the user authorities
     * @param issuer the JWT issuer
     * @param audience the JWT audience
     * @param validityMinutes the token validity in minutes
     * @return enhanced JWT token
     */
    public String generateEnhancedToken(User user, List<GrantedAuthority> authorities, 
                                      String issuer, String audience, int validityMinutes) {
        try {
            Instant now = Instant.now();
            
            // Create custom claims map
            Map<String, Object> customClaims = createCustomClaims(user, authorities);
            
            // Build JWT claims set
            JwtClaimsSet claimsSet = JwtClaimsSet.builder()
                .issuer(issuer)
                .audience(List.of(audience))
                .subject(user.getUsername())
                .issuedAt(now)
                .expiresAt(now.plus(validityMinutes, ChronoUnit.MINUTES))
                .notBefore(now)
                .claim("user_id", user.getId())
                .claim("username", user.getUsername())
                .claim("email", user.getEmail())
                .claim("full_name", user.getFullName())
                .claim("employee_id", user.getEmployeeId())
                .claim("department", user.getDepartment())
                .claim("user_type", user.getUserType())
                .claim("is_active", user.getIsActive())
                .claim("is_locked", user.getIsLocked())
                .claim("failed_attempts", user.getFailedAttempts())
                .claim("roles", extractRoles(authorities))
                .claim("permissions", extractPermissions(authorities))
                .claim("token_type", "Bearer")
                .claim("issued_at", now.toEpochMilli())
                .build();

            // Encode JWT token
            String token = jwtEncoder.encode(JwtEncoderParameters.from(claimsSet)).getTokenValue();
            
            log.debug("Generated enhanced JWT token for user: {} with {} roles and {} permissions", 
                user.getUsername(), 
                extractRoles(authorities).size(),
                extractPermissions(authorities).size());
            
            return token;
            
        } catch (Exception e) {
            log.error("Error generating enhanced JWT token for user: {}", user.getUsername(), e);
            throw new RuntimeException("Failed to generate JWT token", e);
        }
    }

    /**
     * Create custom claims for user
     * Implements secure custom claims creation
     * 
     * @param user the user entity
     * @param authorities the user authorities
     * @return custom claims map
     */
    private Map<String, Object> createCustomClaims(User user, List<GrantedAuthority> authorities) {
        Map<String, Object> claims = new HashMap<>();
        
        // User identification claims
        claims.put("user_id", user.getId());
        claims.put("username", user.getUsername());
        claims.put("email", user.getEmail());
        claims.put("full_name", user.getFullName());
        claims.put("employee_id", user.getEmployeeId());
        claims.put("department", user.getDepartment());
        
        // Security context claims
        claims.put("user_type", user.getUserType());
        claims.put("is_active", user.getIsActive());
        claims.put("is_locked", user.getIsLocked());
        claims.put("failed_attempts", user.getFailedAttempts());
        
        // Role and permission claims
        claims.put("roles", extractRoles(authorities));
        claims.put("permissions", extractPermissions(authorities));
        
        // Token metadata claims
        claims.put("token_type", "Bearer");
        claims.put("issued_at", System.currentTimeMillis());
        
        return claims;
    }

    /**
     * Extract roles from authorities
     * Implements secure role extraction
     * 
     * @param authorities the user authorities
     * @return list of role names
     */
    private List<String> extractRoles(List<GrantedAuthority> authorities) {
        return authorities.stream()
            .map(GrantedAuthority::getAuthority)
            .filter(authority -> authority.startsWith("ROLE_"))
            .map(authority -> authority.substring(5)) // Remove "ROLE_" prefix
            .collect(Collectors.toList());
    }

    /**
     * Extract permissions from authorities
     * Implements secure permission extraction
     * 
     * @param authorities the user authorities
     * @return list of permission names
     */
    private List<String> extractPermissions(List<GrantedAuthority> authorities) {
        return authorities.stream()
            .map(GrantedAuthority::getAuthority)
            .filter(authority -> !authority.startsWith("ROLE_"))
            .collect(Collectors.toList());
    }
} 