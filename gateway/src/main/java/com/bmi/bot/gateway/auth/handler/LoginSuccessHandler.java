package com.bmi.bot.gateway.auth.handler;

import com.bmi.common.audit.Audit;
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

import com.bmi.bot.gateway.auth.service.AuthenticationService;
import com.bmi.bot.gateway.auth.dto.AuthenticationResult;
import com.bmi.common.web.service.ResponseService;
import com.fasterxml.jackson.databind.ObjectMapper;

@Slf4j
@Component
@RequiredArgsConstructor
public class LoginSuccessHandler implements AuthenticationSuccessHandler {

	private final AuthenticationService authenticationService;
	private final ResponseService responseService;
	private final ObjectMapper objectMapper;

	@Override
	@Audit(userType = "AUTH", action = "LOGIN_SUCCESS")
	public void onAuthenticationSuccess(HttpServletRequest request,
									 	 HttpServletResponse response,
									 	 Authentication authentication) throws IOException, ServletException {
		try {
			String username = authentication.getName();
			String clientIp = SecurityConfigHelper.getClientIpAddress(request);
			String clientDomain = SecurityConfigHelper.getClientDomain(request);

			log.info("Authentication successful for user: {} from IP: {} domain: {}",
				username, clientIp, clientDomain);

			// Issue tokens using the service
			AuthenticationResult result = authenticationService.postLoginIssueTokens(username, clientIp);

			response.setStatus(HttpServletResponse.SC_OK);
			response.setContentType("application/json");
			objectMapper.writeValue(response.getWriter(), responseService.success(result, "OK"));
		} catch (Exception e) {
			log.error("Error in login success handler for user: {}", authentication.getName(), e);
			response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
			response.setContentType("application/json");
			response.getWriter().write("{\"error\":\"Internal server error\",\"timestamp\":\"" +
				java.time.Instant.now() + "\"}");
		}
	}
}


