package com.bmi.bot.gateway.auth.controller;

import com.bmi.bot.gateway.auth.dto.AuthenticationResult;
import com.bmi.bot.gateway.auth.dto.LoginRequest;
import com.bmi.bot.gateway.auth.dto.PasswordChangeRequest;
import com.bmi.bot.gateway.auth.dto.PasswordResetResult;
import com.bmi.bot.gateway.auth.entity.SecurityPolicy;
import com.bmi.bot.gateway.auth.service.AuthenticationService;
import com.bmi.bot.gateway.common.security.RateLimiterService;
import com.bmi.bot.gateway.common.util.SecurityUtils;
import com.bmi.common.web.service.ResponseService;
import com.bmi.bot.gateway.common.exception.BusinessException;
import com.bmi.common.web.wrapper.ApiResponse;
import jakarta.servlet.http.HttpServletRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.time.LocalDateTime;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.doNothing;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Test class for AuthenticationController
 */
@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
@DisplayName("Authentication Controller Tests")
class AuthenticationControllerTest {

	@Mock
	private AuthenticationService authenticationService;

	@Mock
	private ResponseService responseService;

	@Mock
	private RateLimiterService rateLimiterService;

	@Mock
	private HttpServletRequest httpRequest;

	private AuthenticationController authenticationController;

	@BeforeEach
	void setUp() {
		authenticationController = new AuthenticationController(
			authenticationService, 
			responseService, 
			rateLimiterService
		);

		when(responseService.success(any(), anyString()))
			.thenAnswer(inv -> ApiResponse.success(inv.getArgument(0), inv.getArgument(1)));
		when(responseService.toResponse(any(ApiResponse.class)))
			.thenAnswer(inv -> ResponseEntity.ok(inv.getArgument(0)));
	}

	@Test
	@DisplayName("Should handle successful superadmin login")
	void shouldHandleSuccessfulSuperadminLogin() {
		// Given
		LoginRequest request = new LoginRequest();
		request.setUsername("superadmin");
		request.setPassword("password");
		
		AuthenticationResult authResult = AuthenticationResult.builder()
			.accessToken("access-token")
			.refreshToken("refresh-token")
			.tokenType("Bearer")
			.expiresIn(3600L)
			.username("superadmin")
			.userType("SUPERADMIN")
			.issuedAt(LocalDateTime.now())
			.expiresAt(LocalDateTime.now().plusHours(1))
			.build();
		
		ApiResponse<AuthenticationResult> result = ApiResponse.success(authResult, "Login successful");
		
		when(httpRequest.getRemoteAddr()).thenReturn("192.168.1.1");
		when(rateLimiterService.isAuthAllowed("192.168.1.1")).thenReturn(true);
		when(authenticationService.authenticateUser("superadmin", "password", "192.168.1.1"))
			.thenReturn(authResult);

		try (MockedStatic<SecurityUtils> mockedSecurityUtils = mockStatic(SecurityUtils.class)) {
			mockedSecurityUtils.when(() -> SecurityUtils.getClientIpAddress(httpRequest))
				.thenReturn("192.168.1.1");

			// When
			ResponseEntity<ApiResponse<AuthenticationResult>> response = 
				authenticationController.login(request, httpRequest);

			// Then
			assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
			assertThat(response.getBody()).isNotNull();
			assertThat(response.getBody().getData()).isEqualTo(authResult);
		}
	}

	@Test
	@DisplayName("Should handle successful regular user login")
	void shouldHandleSuccessfulRegularUserLogin() {
		// Given
		LoginRequest request = new LoginRequest();
		request.setUsername("user");
		request.setPassword("password");
		
		AuthenticationResult authResult = AuthenticationResult.builder()
			.accessToken("access-token")
			.refreshToken("refresh-token")
			.tokenType("Bearer")
			.expiresIn(3600L)
			.username("user")
			.userType("REGULAR_USER")
			.issuedAt(LocalDateTime.now())
			.expiresAt(LocalDateTime.now().plusHours(1))
			.build();
		
		ApiResponse<AuthenticationResult> result = ApiResponse.success(authResult, "Login successful");
		
		when(httpRequest.getRemoteAddr()).thenReturn("192.168.1.1");
		when(rateLimiterService.isAuthAllowed("192.168.1.1")).thenReturn(true);
		when(authenticationService.authenticateUser("user", "password", "192.168.1.1"))
			.thenReturn(authResult);

		try (MockedStatic<SecurityUtils> mockedSecurityUtils = mockStatic(SecurityUtils.class)) {
			mockedSecurityUtils.when(() -> SecurityUtils.getClientIpAddress(httpRequest))
				.thenReturn("192.168.1.1");

			// When
			ResponseEntity<ApiResponse<AuthenticationResult>> response = 
				authenticationController.login(request, httpRequest);

			// Then
			assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
			assertThat(response.getBody()).isNotNull();
			assertThat(response.getBody().getData()).isEqualTo(authResult);
		}
	}

	@Test
	@DisplayName("Should handle failed authentication")
	void shouldHandleFailedAuthentication() {
		// Given
		LoginRequest request = new LoginRequest();
		request.setUsername("user");
		request.setPassword("wrongpassword");
		
		when(httpRequest.getRemoteAddr()).thenReturn("192.168.1.1");
		when(rateLimiterService.isAuthAllowed("192.168.1.1")).thenReturn(true);
		when(authenticationService.authenticateUser("user", "wrongpassword", "192.168.1.1"))
			.thenThrow(new BusinessException("AUTH_FAILED", "Invalid credentials", HttpStatus.UNAUTHORIZED));

		try (MockedStatic<SecurityUtils> mockedSecurityUtils = mockStatic(SecurityUtils.class)) {
			mockedSecurityUtils.when(() -> SecurityUtils.getClientIpAddress(httpRequest))
				.thenReturn("192.168.1.1");

			// When
			assertThatThrownBy(() -> authenticationController.login(request, httpRequest))
				.isInstanceOf(BusinessException.class)
				.hasMessageContaining("AUTH_FAILED");
		}
	}

	@Test
	@DisplayName("Should handle rate limiting")
	void shouldHandleRateLimiting() {
		// Given
		LoginRequest request = new LoginRequest();
		request.setUsername("user");
		request.setPassword("password");
		
		when(httpRequest.getRemoteAddr()).thenReturn("192.168.1.1");
		when(rateLimiterService.isAuthAllowed("192.168.1.1")).thenReturn(false);

		try (MockedStatic<SecurityUtils> mockedSecurityUtils = mockStatic(SecurityUtils.class)) {
			mockedSecurityUtils.when(() -> SecurityUtils.getClientIpAddress(httpRequest))
				.thenReturn("192.168.1.1");

			// When
			assertThatThrownBy(() -> authenticationController.login(request, httpRequest))
				.isInstanceOf(BusinessException.class)
				.hasMessageContaining("RATE_LIMITED");
		}
	}

	@Test
	@DisplayName("Should handle authentication exception")
	void shouldHandleAuthenticationException() {
		// Given
		LoginRequest request = new LoginRequest();
		request.setUsername("user");
		request.setPassword("password");
		
		when(httpRequest.getRemoteAddr()).thenReturn("192.168.1.1");
		when(rateLimiterService.isAuthAllowed("192.168.1.1")).thenReturn(true);
		when(authenticationService.authenticateUser("user", "password", "192.168.1.1"))
			.thenThrow(new RuntimeException("Service error"));

		try (MockedStatic<SecurityUtils> mockedSecurityUtils = mockStatic(SecurityUtils.class)) {
			mockedSecurityUtils.when(() -> SecurityUtils.getClientIpAddress(httpRequest))
				.thenReturn("192.168.1.1");

			// When
			assertThatThrownBy(() -> authenticationController.login(request, httpRequest))
				.isInstanceOf(RuntimeException.class)
				.hasMessageContaining("Service error");
		}
	}

	@Test
	@DisplayName("Should handle superadmin password change")
	void shouldHandleSuperadminPasswordChange() {
		// Given
		PasswordChangeRequest request = new PasswordChangeRequest();
		request.setUsername("superadmin");
		request.setCurrentPassword("oldpass");
		request.setNewPassword("newpass");
		
		doNothing().when(authenticationService).changeSuperadminPassword("superadmin", "oldpass", "newpass", "currentuser");

		try (MockedStatic<SecurityUtils> mockedSecurityUtils = mockStatic(SecurityUtils.class)) {
			mockedSecurityUtils.when(SecurityUtils::getCurrentUsername).thenReturn("currentuser");

			// When
			ResponseEntity<ApiResponse<Void>> response = 
				authenticationController.changeSuperadminPassword(request, httpRequest);

			// Then
			assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
			assertThat(response.getBody()).isNotNull();
			assertThat(response.getBody().getMessage()).contains("Password changed");
		}
	}


	

	@Test
	@DisplayName("Should reset user password")
	void shouldResetUserPassword() {
		// Given
		PasswordResetResult resetResult = new PasswordResetResult();
		when(authenticationService.resetUserPassword("user", "admin"))
			.thenReturn(resetResult);

		try (MockedStatic<SecurityUtils> mockedSecurityUtils = mockStatic(SecurityUtils.class)) {
			mockedSecurityUtils.when(SecurityUtils::getCurrentUsername).thenReturn("admin");

			// When
			ResponseEntity<ApiResponse<PasswordResetResult>> response = 
				authenticationController.resetUserPassword("user");

			// Then
			assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
			assertThat(response.getBody()).isNotNull();
			assertThat(response.getBody().getData()).isEqualTo(resetResult);
		}
	}

	@Test
	@DisplayName("Should perform health check")
	void shouldPerformHealthCheck() {
		// Given
		SecurityPolicy policy = mock(SecurityPolicy.class);
		when(authenticationService.getSecurityPolicy(false)).thenReturn(policy);

		// When
		ResponseEntity<ApiResponse<Object>> response = 
			authenticationController.healthCheck();

		// Then
		assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
		assertThat(response.getBody()).isNotNull();
		assertThat(response.getBody().getData()).isInstanceOf(Map.class);
		
		@SuppressWarnings("unchecked")
		Map<String, Object> data = (Map<String, Object>) response.getBody().getData();
		assertThat(data.get("status")).isEqualTo("UP");
		assertThat(data.get("securityPolicy")).isEqualTo("ACTIVE");
	}

	
} 