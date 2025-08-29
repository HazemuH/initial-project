package com.bmi.bot.gateway.auth.handler;

import com.bmi.bot.gateway.common.audit.AuditEventPublisher;
import com.bmi.bot.gateway.common.config.SecurityConfigHelper;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;

/**
 * Regular User Authentication Success Handler
 * Handles successful regular user login with LDAP integration
 * - LDAP result logging
 * - Standard audit logging
 * - Regular user session management
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class RegularUserSuccessHandler implements AuthenticationSuccessHandler {

	private final AuditEventPublisher auditEventPublisher;

	@Override
	public void onAuthenticationSuccess(HttpServletRequest request, 
										 HttpServletResponse response, 
										 Authentication authentication) throws IOException, ServletException {
		try {
			String username = authentication.getName();
			String clientIp = SecurityConfigHelper.getClientIpAddress(request);
			String clientDomain = getClientDomain(request);

			log.info("Regular user authentication successful for user: {} from IP: {} domain: {}", 
				username, clientIp, clientDomain);

			// Publish audit event
			auditEventPublisher.publishAudit("REGULAR_USER", "LOGIN_SUCCESS", username, clientIp, clientDomain, null);

			request.getSession().setAttribute("SPRING_SECURITY_CONTEXT", authentication);
			request.getSession().setAttribute("USER_TYPE", "REGULAR_USER");
			request.getSession().setAttribute("CLIENT_IP", clientIp);
			request.getSession().setAttribute("CLIENT_DOMAIN", clientDomain);

			request.getRequestDispatcher("/api/v1/auth/regular/me").forward(request, response);
		} catch (Exception e) {
			log.error("Error in regular user success handler for user: {}", authentication.getName(), e);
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
} 