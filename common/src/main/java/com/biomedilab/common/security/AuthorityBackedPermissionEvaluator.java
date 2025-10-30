package com.biomedilab.common.security;

import org.springframework.security.access.PermissionEvaluator;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;

import java.io.Serializable;

/**
 * PermissionEvaluator that delegates to authorities present in Authentication.
 * Rules:
 * - If ROLE_SUPERADMIN is present, allow all.
 * - Otherwise, expect authority formatted as OBJECT_ACTION (e.g., APPLICATION_READ).
 */
public class AuthorityBackedPermissionEvaluator implements PermissionEvaluator {

    @Override
    public boolean hasPermission(Authentication authentication, Object targetDomainObject, Object permission) {
        return hasAuthority(authentication, targetDomainObject, permission);
    }

    @Override
    public boolean hasPermission(Authentication authentication, Serializable targetId, String targetType, Object permission) {
        return hasAuthority(authentication, targetType, permission);
    }

    private boolean hasAuthority(Authentication authentication, Object object, Object action) {
        if (authentication == null || authentication.getAuthorities() == null) return false;

        for (GrantedAuthority ga : authentication.getAuthorities()) {
            String auth = ga.getAuthority();
            if ("ROLE_SUPERADMIN".equals(auth)) return true;
        }

        String objectKey = String.valueOf(object).toUpperCase().replaceAll("[^A-Z0-9_]", "_");
        String actionKey = String.valueOf(action).toUpperCase().replaceAll("[^A-Z0-9_]", "_");
        String required = objectKey + "_" + actionKey;

        for (GrantedAuthority ga : authentication.getAuthorities()) {
            if (required.equals(ga.getAuthority())) return true;
        }
        return false;
    }
}


