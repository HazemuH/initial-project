package com.biomedilab.gateway.auth.handler;

import com.biomedilab.gateway.auth.dto.AuthenticationResult;
import com.biomedilab.gateway.auth.repository.UserRepository;
import com.biomedilab.gateway.auth.service.AuthenticationService;
import com.biomedilab.gateway.common.client.UtilityEmailClient;
import com.biomedilab.gateway.common.config.SecurityConfigHelper;
import com.biomedilab.common.audit.Audit;
import com.biomedilab.common.web.service.ResponseService;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Slf4j
@Component
@RequiredArgsConstructor
public class LoginSuccessHandler implements AuthenticationSuccessHandler {

	private final AuthenticationService authenticationService;
	private final ResponseService responseService;
	private final ObjectMapper objectMapper;
    private final UtilityEmailClient emailClient;
    private final UserRepository userRepository;

	@Override
	@Audit(menu = "AUTH", action = "LOGIN_SUCCESS")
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

            // Fire-and-forget login notification (best-effort)
            try {
                var userOpt = userRepository.findByUsername(username);
                if (userOpt.isPresent()) {
                    String email = userOpt.get().getEmail();
                    if (email != null && !email.isBlank()) {
                        java.util.Map<String, Object> data = new java.util.HashMap<>();
                        data.put("title", "Pemberitahuan Login");
                        data.put("heading", "Pemberitahuan Login");
                        data.put("username", username);
                        data.put("ip", clientIp);
                        data.put("domain", clientDomain);
                        data.put("loginAt", java.time.OffsetDateTime.now().toString());
                        emailClient.sendEmail(email, "Login Alert", "login-alert", data);
                    }
                }
            } catch (Exception ignore) { }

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

