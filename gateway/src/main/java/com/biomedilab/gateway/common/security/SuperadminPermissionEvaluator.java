package com.biomedilab.gateway.common.security;

import org.springframework.security.access.PermissionEvaluator;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Component;

import java.io.Serializable;
import java.util.Collection;
import java.util.Locale;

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
		// Direct authority check
		boolean hasAuth = hasAuthority(authentication, required);
		if (hasAuth) {
			System.out.println("Required permission: " + required + ", Has authority: true, Authentication: " + authentication);
			return true;
		}
		// Alias mapping: *_READ -> *_VIEW (DB enum uses VIEW)
		String alias = toAlias(required);
		if (alias != null && hasAuthority(authentication, alias)) {
			System.out.println("Alias permission matched: " + alias + ", Authentication: " + authentication);
			return true;
		}
		// Fallback: check raw JWT claims 'permissions' if present
		if (authentication instanceof JwtAuthenticationToken jwtAuth) {
			Jwt jwt = jwtAuth.getToken();
			Object permsObj = jwt.getClaims().get("permissions");
			if (permsObj instanceof java.util.Collection<?> perms) {
				boolean claimMatch = perms.stream().map(String::valueOf)
					.anyMatch(p -> p.equalsIgnoreCase(required) || (alias != null && p.equalsIgnoreCase(alias)));
				System.out.println("JWT claim permissions contains required/alias: " + claimMatch);
				if (claimMatch) {
					return true;
				}
			}
		}
		System.out.println("Required permission: " + required + ", Has authority: false, Authentication: " + authentication);
		return false;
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

		System.out.println("Authorities: " + authorities);
		System.out.println("Checking required authority: " + authorityName);
		if (authorities == null) {
			return false;
		}
		for (GrantedAuthority ga : authorities) {
			String granted = ga.getAuthority();
			System.out.println("Comparing granted authority: " + granted + " with required: " + authorityName);
			if (authorityName.equals(granted)) {
				System.out.println("Authority match found: " + granted);
				return true;
			}
		}
		System.out.println("No authority matched for required: " + authorityName);
		return false;
	}

	private String toAlias(String required) {
		if (required == null) {
			return null;
		}
		if (required.endsWith("_READ")) {
			return required.substring(0, required.length() - 5) + "_VIEW";
		}
		return null;
	}
} 