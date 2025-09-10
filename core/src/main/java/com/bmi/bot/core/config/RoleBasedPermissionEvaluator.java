package com.bmi.bot.core.config;
import org.springframework.security.access.PermissionEvaluator;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;

import java.io.Serializable;

/**
 * Simple permission evaluator that grants permission when user has ROLE_SUPERADMIN.
 * Replace with real RBAC integration when core adopts dynamic permissions.
 */
public class RoleBasedPermissionEvaluator implements PermissionEvaluator {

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
        // 1) Check ROLE-based authority
        for (GrantedAuthority authority : authentication.getAuthorities()) {
            if ("ROLE_SUPERADMIN".equals(authority.getAuthority())) {
                return true;
            }
        }
        // 2) Fallback: check JWT claim userType=SUPERADMIN from gateway-issued tokens
        Object principal = authentication.getPrincipal();
        if (principal instanceof org.springframework.security.oauth2.jwt.Jwt jwt) {
            Object claim = jwt.getClaims().get("userType");
            String userType = claim != null ? String.valueOf(claim) : null;
            if (userType != null && userType.equalsIgnoreCase("SUPERADMIN")) {
                return true;
            }
        }
        return false;
    }
}


