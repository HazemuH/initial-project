package com.biomedilab.core.config;
import org.springframework.security.access.PermissionEvaluator;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;

import java.io.Serializable;
import java.util.Collections;
import java.util.Map;

/**
 * Simple permission evaluator that grants permission when user has ROLE_SUPERADMIN.
 * Replace with real RBAC integration when core adopts dynamic permissions.
 */
public class RoleBasedPermissionEvaluator implements PermissionEvaluator {

    private static final String ROLE_SUPERADMIN = "ROLE_SUPERADMIN";
    private static final String CLAIM_USER_TYPE = "userType";
    private static final String CLAIM_USER_TYPE_ALT = "user_type";
    private static final String USER_TYPE_SUPERADMIN = "SUPERADMIN";

    @Override
    public boolean hasPermission(Authentication authentication, Object targetDomainObject, Object permission) {
        return hasSuperadmin(authentication);
    }

    @Override
    public boolean hasPermission(Authentication authentication, Serializable targetId, String targetType, Object permission) {
        return hasSuperadmin(authentication);
    }

    private boolean hasSuperadmin(Authentication authentication) {
        if (authentication == null || authentication.getAuthorities() == null) return false;
        for (GrantedAuthority authority : authentication.getAuthorities()) {
            if (ROLE_SUPERADMIN.equals(authority.getAuthority())) {
                return true;
            }
        }
        Map<String, Object> claims = extractClaims(authentication);
        Object type = claims.get(CLAIM_USER_TYPE);
        if (type == null) {
            type = claims.get(CLAIM_USER_TYPE_ALT);
        }
        return type != null && USER_TYPE_SUPERADMIN.equalsIgnoreCase(String.valueOf(type));
    }

    private Map<String, Object> extractClaims(Authentication authentication) {
        if (authentication instanceof JwtAuthenticationToken jwtAuth) {
            Jwt jwt = jwtAuth.getToken();
            return jwt.getClaims();
        }
        Object principal = authentication.getPrincipal();
        if (principal instanceof Jwt jwt) {
            return jwt.getClaims();
        }
        return Collections.emptyMap();
    }
}


