package com.bmi.bot.gateway.common.security;

import java.io.Serializable;
import java.util.Collection;
import java.util.Locale;
import org.springframework.security.access.PermissionEvaluator;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Component;

@Component
public class SuperadminPermissionEvaluator implements PermissionEvaluator {

	@Override
	public boolean hasPermission(Authentication authentication, Object targetDomainObject, Object permission) {
		System.out.println("=== SuperadminPermissionEvaluator.hasPermission called ===");
		System.out.println("Authentication: " + (authentication != null ? authentication.getClass().getSimpleName() : "null"));
		System.out.println("Principal: " + (authentication != null ? authentication.getPrincipal().getClass().getSimpleName() : "null"));
		System.out.println("Authorities: " + (authentication != null ? authentication.getAuthorities() : "null"));
		System.out.println("Target: " + targetDomainObject + ", Permission: " + permission);
		
		if (authentication == null) {
			System.out.println("Authentication is null - DENIED");
			return false;
		}
		
		boolean superadmin = isSuperadmin(authentication);
		System.out.println("Is Superadmin: " + superadmin);
		
		if (superadmin) {
			System.out.println("SUPERADMIN ACCESS GRANTED");
			return true;
		}
		
		String required = buildPermissionName(targetDomainObject, permission);
		boolean hasAuth = hasAuthority(authentication, required);
		System.out.println("Required permission: " + required + ", Has authority: " + hasAuth);
		return hasAuth;
	}

	@Override
	public boolean hasPermission(Authentication authentication, Serializable targetId, String targetType, Object permission) {
		if (authentication == null) {
			return false;
		}
		if (isSuperadmin(authentication)) {
			return true;
		}
		String required = buildPermissionName(targetType, permission);
		return hasAuthority(authentication, required);
	}

	private boolean isSuperadmin(Authentication authentication) {
		Object principal = authentication.getPrincipal();
		if (principal instanceof CustomUserDetails) {
			return ((CustomUserDetails) principal).isSuperadmin();
		}
		// If granted authorities contain ROLE_SUPERADMIN, bypass RBAC
		if (hasAuthority(authentication, "ROLE_SUPERADMIN")) {
			return true;
		}
		if (authentication instanceof JwtAuthenticationToken) {
			JwtAuthenticationToken token = (JwtAuthenticationToken) authentication;
			Jwt jwt = token.getToken();
			Object type = jwt.getClaims().get("user_type");
			if (type == null) {
				type = jwt.getClaims().get("userType");
			}
			return type != null && "SUPERADMIN".equalsIgnoreCase(String.valueOf(type));
		}
		return false;
	}

	private String buildPermissionName(Object resource, Object action) {
		String res = resource != null ? String.valueOf(resource).toUpperCase(Locale.ROOT) : "";
		String act = action != null ? String.valueOf(action).toUpperCase(Locale.ROOT) : "";
		return res + "_" + act;
	}

	private boolean hasAuthority(Authentication authentication, String authorityName) {
		Collection<? extends GrantedAuthority> authorities = authentication.getAuthorities();
		if (authorities == null) {
			return false;
		}
		for (GrantedAuthority ga : authorities) {
			if (authorityName.equals(ga.getAuthority())) {
				return true;
			}
		}
		return false;
	}
} 