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
		when(authenticationService.isSuperadminUser("superadmin")).thenReturn(true);
		when(authenticationService.authenticateSuperadmin("superadmin", "password", "192.168.1.1"))
			.thenReturn(result);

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
		when(authenticationService.isSuperadminUser("user")).thenReturn(false);
		when(authenticationService.authenticateRegularUser("user", "password", "192.168.1.1"))
			.thenReturn(result);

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
		
		ApiResponse<AuthenticationResult> result = ApiResponse.error("Invalid credentials");
		
		when(httpRequest.getRemoteAddr()).thenReturn("192.168.1.1");
		when(rateLimiterService.isAuthAllowed("192.168.1.1")).thenReturn(true);
		when(authenticationService.isSuperadminUser("user")).thenReturn(false);
		when(authenticationService.authenticateRegularUser("user", "wrongpassword", "192.168.1.1"))
			.thenReturn(result);

		try (MockedStatic<SecurityUtils> mockedSecurityUtils = mockStatic(SecurityUtils.class)) {
			mockedSecurityUtils.when(() -> SecurityUtils.getClientIpAddress(httpRequest))
				.thenReturn("192.168.1.1");

			// When
			ResponseEntity<ApiResponse<AuthenticationResult>> response = 
				authenticationController.login(request, httpRequest);

			// Then
			assertThat(response.getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
			assertThat(response.getBody()).isNotNull();
			assertThat(response.getBody().getData()).isEqualTo(result.getData());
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
			ResponseEntity<ApiResponse<AuthenticationResult>> response = 
				authenticationController.login(request, httpRequest);

			// Then
			assertThat(response.getStatusCode()).isEqualTo(HttpStatus.TOO_MANY_REQUESTS);
			assertThat(response.getBody()).isNotNull();
			assertThat(response.getBody().getMessage()).contains("Too many login attempts");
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
		when(authenticationService.isSuperadminUser("user")).thenThrow(new RuntimeException("Service error"));

		try (MockedStatic<SecurityUtils> mockedSecurityUtils = mockStatic(SecurityUtils.class)) {
			mockedSecurityUtils.when(() -> SecurityUtils.getClientIpAddress(httpRequest))
				.thenReturn("192.168.1.1");

			// When
			ResponseEntity<ApiResponse<AuthenticationResult>> response = 
				authenticationController.login(request, httpRequest);

			// Then
			assertThat(response.getStatusCode()).isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR);
			assertThat(response.getBody()).isNotNull();
			assertThat(response.getBody().getMessage()).contains("Internal server error");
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
		
		ApiResponse<Void> result = ApiResponse.success("Password changed successfully");
		
		when(authenticationService.changeSuperadminPassword("superadmin", "oldpass", "newpass", "currentuser"))
			.thenReturn(result);

		try (MockedStatic<SecurityUtils> mockedSecurityUtils = mockStatic(SecurityUtils.class)) {
			mockedSecurityUtils.when(SecurityUtils::getCurrentUsername).thenReturn("currentuser");

			// When
			ResponseEntity<ApiResponse<Void>> response = 
				authenticationController.changeSuperadminPassword(request, httpRequest);

			// Then
			assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
			assertThat(response.getBody()).isNotNull();
			assertThat(response.getBody().getMessage()).contains("Password changed successfully");
		}
	}

	@Test
	@DisplayName("Should handle superadmin account unlock")
	void shouldHandleSuperadminAccountUnlock() {
		// Given
		ApiResponse<Void> result = ApiResponse.success("Account unlocked successfully");
		
		when(authenticationService.unlockSuperadminAccount("superadmin", "currentuser"))
			.thenReturn(result);

		try (MockedStatic<SecurityUtils> mockedSecurityUtils = mockStatic(SecurityUtils.class)) {
			mockedSecurityUtils.when(SecurityUtils::getCurrentUsername).thenReturn("currentuser");

			// When
			ResponseEntity<ApiResponse<Void>> response = 
				authenticationController.unlockSuperadminAccount("superadmin");

			// Then
			assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
			assertThat(response.getBody()).isNotNull();
			assertThat(response.getBody().getMessage()).contains("Account unlocked successfully");
		}
	}

	@Test
	@DisplayName("Should get superadmin profile")
	void shouldGetSuperadminProfile() {
		// Given
		try (MockedStatic<SecurityUtils> mockedSecurityUtils = mockStatic(SecurityUtils.class)) {
			mockedSecurityUtils.when(SecurityUtils::getCurrentUsername).thenReturn("superadmin");

			// When
			ResponseEntity<ApiResponse<Object>> response = 
				authenticationController.getSuperadminProfile();

			// Then
			assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
			assertThat(response.getBody()).isNotNull();
			assertThat(response.getBody().getData()).isInstanceOf(Map.class);
			
			@SuppressWarnings("unchecked")
			Map<String, Object> data = (Map<String, Object>) response.getBody().getData();
			assertThat(data.get("username")).isEqualTo("superadmin");
			assertThat(data.get("userType")).isEqualTo("SUPERADMIN");
		}
	}

	@Test
	@DisplayName("Should get regular user profile")
	void shouldGetRegularUserProfile() {
		// Given
		try (MockedStatic<SecurityUtils> mockedSecurityUtils = mockStatic(SecurityUtils.class)) {
			mockedSecurityUtils.when(SecurityUtils::getCurrentUsername).thenReturn("user");

			// When
			ResponseEntity<ApiResponse<Object>> response = 
				authenticationController.getRegularUserProfile();

			// Then
			assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
			assertThat(response.getBody()).isNotNull();
			assertThat(response.getBody().getData()).isInstanceOf(Map.class);
			
			@SuppressWarnings("unchecked")
			Map<String, Object> data = (Map<String, Object>) response.getBody().getData();
			assertThat(data.get("username")).isEqualTo("user");
			assertThat(data.get("userType")).isEqualTo("REGULAR_USER");
		}
	}

	@Test
	@DisplayName("Should reset user password")
	void shouldResetUserPassword() {
		// Given
		PasswordResetResult resetResult = new PasswordResetResult();
		ApiResponse<PasswordResetResult> result = ApiResponse.success(resetResult, "Password reset successful");
		
		when(authenticationService.resetUserPassword("user", "admin"))
			.thenReturn(result);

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

	@Test
	@DisplayName("Should perform superadmin health check")
	void shouldPerformSuperadminHealthCheck() {
		// When
		ResponseEntity<ApiResponse<Object>> response = 
			authenticationController.superadminHealthCheck();

		// Then
		assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
		assertThat(response.getBody()).isNotNull();
		assertThat(response.getBody().getData()).isInstanceOf(Map.class);
		
		@SuppressWarnings("unchecked")
		Map<String, Object> data = (Map<String, Object>) response.getBody().getData();
		assertThat(data.get("status")).isEqualTo("UP");
		assertThat(data.get("userType")).isEqualTo("SUPERADMIN");
	}

	@Test
	@DisplayName("Should perform regular user health check")
	void shouldPerformRegularUserHealthCheck() {
		// When
		ResponseEntity<ApiResponse<Object>> response = 
			authenticationController.regularUserHealthCheck();

		// Then
		assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
		assertThat(response.getBody()).isNotNull();
		assertThat(response.getBody().getData()).isInstanceOf(Map.class);
		
		@SuppressWarnings("unchecked")
		Map<String, Object> data = (Map<String, Object>) response.getBody().getData();
		assertThat(data.get("status")).isEqualTo("UP");
		assertThat(data.get("userType")).isEqualTo("REGULAR_USER");
	}
} 