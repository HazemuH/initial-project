package com.bmi.bot.gateway.auth.handler;

import com.bmi.bot.gateway.common.audit.AuditEventPublisher;
import com.bmi.bot.gateway.common.config.SecurityConfigHelper;
import com.bmi.common.exception.UserAccountException;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.LockedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.authentication.AuthenticationFailureHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;

/**
 * Regular User Authentication Failure Handler
 * Handles failed regular user login with LDAP integration
 * - LDAP failure logging
 * - Standard audit logging
 * - Security event tracking
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class RegularUserFailureHandler implements AuthenticationFailureHandler {

	private final AuditEventPublisher auditEventPublisher;

	@Override
	public void onAuthenticationFailure(HttpServletRequest request, 
										 HttpServletResponse response, 
										 AuthenticationException exception) throws IOException, ServletException {
		try {
			String username = request.getParameter("username");
			String clientIp = SecurityConfigHelper.getClientIpAddress(request);
			String clientDomain = getClientDomain(request);
			String errorMessage = getErrorMessage(exception);

			log.warn("Regular user authentication failure for IP: {} - Domain: {} - User: {} - Error: {}", 
				clientIp, clientDomain, username, exception.getMessage());

			// Publish audit and security events
			auditEventPublisher.publishAudit("REGULAR_USER", "LOGIN_FAILURE", username, clientIp, clientDomain, exception.getMessage());
			auditEventPublisher.publishSecurityEvent("REGULAR_USER_LOGIN_FAILURE", username, clientIp, clientDomain, exception.getClass().getSimpleName());

			response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
			response.setContentType("application/json");
			response.getWriter().write("{\"error\":\"" + errorMessage + "\",\"timestamp\":\"" + 
				java.time.Instant.now() + "\",\"userType\":\"REGULAR_USER\"}");
		} catch (Exception e) {
			log.error("Error in regular user failure handler", e);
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

	/**
	 * Get user-friendly error message
	 */
	private String getErrorMessage(AuthenticationException exception) {
		if (exception instanceof UserAccountException.UserPasswordIsNotSetException) {
			return "User password is not set. Please contact administrator.";
		} else if (exception instanceof UserAccountException.UserAccountLockedException) {
			return "Your account has been locked due to multiple failed login attempts. Please contact administrator.";
		} else if (exception instanceof UserAccountException.UserAccountDisabledException) {
			return "Your account has been disabled. Please contact administrator.";
		} else if (exception instanceof BadCredentialsException) {
			return "Invalid username or password. Please try again.";
		} else if (exception instanceof LockedException) {
			return "Your account has been locked. Please contact administrator.";
		} else if (exception instanceof DisabledException) {
			return "Your account has been disabled. Please contact administrator.";
		} else {
			return "Authentication failed. Please try again or contact administrator.";
		}
	}
} 