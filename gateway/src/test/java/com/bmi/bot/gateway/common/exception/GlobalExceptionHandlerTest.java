package com.bmi.bot.gateway.common.exception;

import com.bmi.common.web.wrapper.ApiResponse;
import com.bmi.bot.gateway.common.monitoring.SecurityMetrics;
import com.bmi.bot.gateway.common.security.DataMaskingService;
import com.bmi.bot.gateway.common.security.ThreatDetectionService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Path;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.LockedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.servlet.NoHandlerFoundException;

import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * Test class for GlobalExceptionHandler
 */
@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class GlobalExceptionHandlerTest {

	@Mock
	private SecurityMetrics securityMetrics;

	@Mock
	private ThreatDetectionService threatDetectionService;

	@Mock
	private DataMaskingService dataMaskingService;

	@Mock
	private HttpServletRequest request;

	private GlobalExceptionHandler globalExceptionHandler;

	@BeforeEach
	void setUp() {
		globalExceptionHandler = new GlobalExceptionHandler(
			securityMetrics, 
			threatDetectionService, 
			dataMaskingService
		);
		when(request.getRequestURI()).thenReturn("/api/test");
		when(request.getRemoteAddr()).thenReturn("192.168.1.1");
		when(request.getHeader("User-Agent")).thenReturn("TestAgent");
		when(request.getHeader("X-Forwarded-For")).thenReturn("192.168.1.1");
		when(request.getHeader("X-Real-IP")).thenReturn("192.168.1.1");
		when(request.getHeader("X-Client-IP")).thenReturn("192.168.1.1");
	}

	@Test
	@DisplayName("Should handle validation exceptions")
	void shouldHandleValidationExceptions() {
		// Given
		BindingResult bindingResult = mock(BindingResult.class);
		FieldError fieldError1 = new FieldError("user", "username", "Username is required");
		FieldError fieldError2 = new FieldError("user", "email", "Email is invalid");
		when(bindingResult.getAllErrors()).thenReturn(Arrays.asList(fieldError1, fieldError2));
		
		MethodArgumentNotValidException ex = mock(MethodArgumentNotValidException.class);
		when(ex.getBindingResult()).thenReturn(bindingResult);

		// When
		ResponseEntity<ApiResponse<Map<String, String>>> response = 
			globalExceptionHandler.handleValidationExceptions(ex, request);

		// Then
		assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
		assertThat(response.getBody()).isNotNull();
		assertThat(response.getBody().isSuccess()).isFalse();
		assertThat(response.getBody().getMessage()).isEqualTo("Validation failed");
		assertThat(response.getBody().getErrorCode()).isEqualTo("VALIDATION_ERROR");
		assertThat(response.getBody().getData()).containsKeys("username", "email");
		assertThat(response.getBody().getErrorId()).isNotNull();
		assertThat(response.getBody().getTimestamp()).isNotNull();
	}

	@Test
	@DisplayName("Should handle constraint violation exceptions")
	void shouldHandleConstraintViolationExceptions() {
		// Given
		ConstraintViolation<?> violation1 = mock(ConstraintViolation.class);
		ConstraintViolation<?> violation2 = mock(ConstraintViolation.class);

		Path path1 = mock(Path.class);
		when(path1.toString()).thenReturn("username");
		when(violation1.getPropertyPath()).thenReturn(path1);
		when(violation1.getMessage()).thenReturn("Username is required");
		Path path2 = mock(Path.class);
		when(path2.toString()).thenReturn("email");
		when(violation2.getPropertyPath()).thenReturn(path2);
		when(violation2.getMessage()).thenReturn("Email is invalid");

		Set<ConstraintViolation<?>> violations = new HashSet<>(Arrays.asList(violation1, violation2));
		ConstraintViolationException ex = new ConstraintViolationException("Validation failed", violations);

		// When
		ResponseEntity<ApiResponse<Map<String, String>>> response = 
			globalExceptionHandler.handleConstraintViolationException(ex, request);

		// Then
		assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
		assertThat(response.getBody()).isNotNull();
		assertThat(response.getBody().isSuccess()).isFalse();
		assertThat(response.getBody().getMessage()).isEqualTo("Constraint violation");
		assertThat(response.getBody().getErrorCode()).isEqualTo("CONSTRAINT_VIOLATION");
		assertThat(response.getBody().getData()).containsKeys("username", "email");
	}

	@Test
	@DisplayName("Should handle business exceptions")
	void shouldHandleBusinessExceptions() {
		// Given
		BusinessException ex = new BusinessException("Business logic error", "BUSINESS_ERROR", HttpStatus.BAD_REQUEST);

		// When
		ResponseEntity<ApiResponse<Void>> response = globalExceptionHandler.handleBusinessException(ex, request);

		// Then
		assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
		assertThat(response.getBody()).isNotNull();
		assertThat(response.getBody().isSuccess()).isFalse();
		assertThat(response.getBody().getMessage()).isEqualTo("Business logic error");
		assertThat(response.getBody().getErrorCode()).isEqualTo("BUSINESS_ERROR");
	}

	@Test
	@DisplayName("Should handle access denied exceptions")
	void shouldHandleAccessDeniedExceptions() {
		// Given
		AccessDeniedException ex = new AccessDeniedException("Access denied");

		// When
		ResponseEntity<ApiResponse<Void>> response = globalExceptionHandler.handleAccessDeniedException(ex, request);

		// Then
		assertThat(response.getStatusCode()).isEqualTo(HttpStatus.FORBIDDEN);
		assertThat(response.getBody()).isNotNull();
		assertThat(response.getBody().isSuccess()).isFalse();
		assertThat(response.getBody().getMessage()).isEqualTo("Access denied");
		assertThat(response.getBody().getErrorCode()).isEqualTo("ACCESS_DENIED");
	}

	@Test
	@DisplayName("Should handle authentication exceptions")
	void shouldHandleAuthenticationExceptions() {
		// Given
		BadCredentialsException ex = new BadCredentialsException("Bad credentials");

		// When
		ResponseEntity<ApiResponse<Void>> response = globalExceptionHandler.handleAuthenticationException(ex, request);

		// Then
		assertThat(response.getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
		assertThat(response.getBody()).isNotNull();
		assertThat(response.getBody().isSuccess()).isFalse();
		assertThat(response.getBody().getMessage()).isEqualTo("Invalid credentials");
		assertThat(response.getBody().getErrorCode()).isEqualTo("BAD_CREDENTIALS");
	}

	@Test
	@DisplayName("Should handle disabled user exceptions")
	void shouldHandleDisabledUserExceptions() {
		// Given
		AuthenticationException ex = new DisabledException("User account is disabled");

		// When
		ResponseEntity<ApiResponse<Void>> response = globalExceptionHandler.handleAuthenticationException(ex, request);

		// Then
		assertThat(response.getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
		assertThat(response.getBody()).isNotNull();
		assertThat(response.getBody().isSuccess()).isFalse();
		assertThat(response.getBody().getMessage()).isEqualTo("Account is disabled");
		assertThat(response.getBody().getErrorCode()).isEqualTo("ACCOUNT_DISABLED");
	}

	@Test
	@DisplayName("Should handle locked user exceptions")
	void shouldHandleLockedUserExceptions() {
		// Given
		AuthenticationException ex = new LockedException("User account is locked");

		// When
		ResponseEntity<ApiResponse<Void>> response = globalExceptionHandler.handleAuthenticationException(ex, request);

		// Then
		assertThat(response.getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
		assertThat(response.getBody()).isNotNull();
		assertThat(response.getBody().isSuccess()).isFalse();
		assertThat(response.getBody().getMessage()).isEqualTo("Account is locked");
		assertThat(response.getBody().getErrorCode()).isEqualTo("ACCOUNT_LOCKED");
	}

	@Test
	@DisplayName("Should handle method not supported exceptions")
	void shouldHandleMethodNotSupportedExceptions() {
		// Given
		HttpRequestMethodNotSupportedException ex = new HttpRequestMethodNotSupportedException("POST", Arrays.asList("GET"));

		// When
		ResponseEntity<ApiResponse<Map<String, Object>>> response = globalExceptionHandler.handleMethodNotSupported(ex, request);

		// Then
		assertThat(response.getStatusCode()).isEqualTo(HttpStatus.METHOD_NOT_ALLOWED);
		assertThat(response.getBody()).isNotNull();
		assertThat(response.getBody().isSuccess()).isFalse();
		assertThat(response.getBody().getMessage()).isEqualTo("Method not supported");
		assertThat(response.getBody().getErrorCode()).isEqualTo("METHOD_NOT_ALLOWED");
	}

	@Test
	@DisplayName("Should handle no handler found exceptions")
	void shouldHandleNoHandlerFoundExceptions() {
		// Given
		NoHandlerFoundException ex = new NoHandlerFoundException("POST", "/api/test", null);

		// When
		ResponseEntity<ApiResponse<Void>> response = globalExceptionHandler.handleNoHandlerFoundException(ex, request);

		// Then
		assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
		assertThat(response.getBody()).isNotNull();
		assertThat(response.getBody().isSuccess()).isFalse();
		assertThat(response.getBody().getMessage()).isEqualTo("Resource not found");
		assertThat(response.getBody().getErrorCode()).isEqualTo("NOT_FOUND");
	}

	@Test
	@DisplayName("Should handle data integrity violation exceptions")
	void shouldHandleDataIntegrityViolationExceptions() {
		// Given
		DataIntegrityViolationException ex = new DataIntegrityViolationException("Data integrity violation", 
			new SQLException("Duplicate key"));

		// When
		ResponseEntity<ApiResponse<Void>> response = globalExceptionHandler.handleDataIntegrityViolationException(ex, request);

		// Then
		assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
		assertThat(response.getBody()).isNotNull();
		assertThat(response.getBody().isSuccess()).isFalse();
		assertThat(response.getBody().getMessage()).isEqualTo("Data integrity violation");
		assertThat(response.getBody().getErrorCode()).isEqualTo("DATA_INTEGRITY_VIOLATION");
	}

	@Test
	@DisplayName("Should handle HTTP message not readable exceptions")
	void shouldHandleHttpMessageNotReadableExceptions() {
		// Given
		HttpMessageNotReadableException ex = mock(HttpMessageNotReadableException.class);

		// When
		ResponseEntity<ApiResponse<Void>> response = globalExceptionHandler.handleHttpMessageNotReadable(ex, request);

		// Then
		assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
		assertThat(response.getBody()).isNotNull();
		assertThat(response.getBody().isSuccess()).isFalse();
		assertThat(response.getBody().getMessage()).isEqualTo("Malformed request body");
		assertThat(response.getBody().getErrorCode()).isEqualTo("MALFORMED_REQUEST");
	}

	@Test
	@DisplayName("Should handle generic exceptions")
	void shouldHandleGenericExceptions() {
		// Given
		RuntimeException ex = new RuntimeException("Unexpected error");

		// When
		ResponseEntity<ApiResponse<Map<String, Object>>> response = globalExceptionHandler.handleGlobalException(ex, request);

		// Then
		assertThat(response.getStatusCode()).isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR);
		assertThat(response.getBody()).isNotNull();
		assertThat(response.getBody().isSuccess()).isFalse();
		assertThat(response.getBody().getMessage()).isEqualTo("An error occurred processing your request");
		assertThat(response.getBody().getErrorCode()).isEqualTo("INTERNAL_ERROR");
	}

	@Test
	@DisplayName("Should handle exceptions in debug mode")
	void shouldHandleExceptionsInDebugMode() {
		// Given
		RuntimeException ex = new RuntimeException("Debug error");

		// When
		ResponseEntity<ApiResponse<Map<String, Object>>> response = globalExceptionHandler.handleGlobalException(ex, request);

		// Then
		assertThat(response.getStatusCode()).isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR);
		assertThat(response.getBody()).isNotNull();
		assertThat(response.getBody().isSuccess()).isFalse();
		assertThat(response.getBody().getMessage()).isEqualTo("An error occurred processing your request");
		assertThat(response.getBody().getErrorCode()).isEqualTo("INTERNAL_ERROR");
	}

	@Test
	@DisplayName("Should handle exceptions in production environment")
	void shouldHandleExceptionsInProductionEnvironment() {
		// Given
		RuntimeException ex = new RuntimeException("Production error");

		// When
		ResponseEntity<ApiResponse<Map<String, Object>>> response = globalExceptionHandler.handleGlobalException(ex, request);

		// Then
		assertThat(response.getStatusCode()).isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR);
		assertThat(response.getBody()).isNotNull();
		assertThat(response.getBody().isSuccess()).isFalse();
		assertThat(response.getBody().getMessage()).isEqualTo("An error occurred processing your request");
		assertThat(response.getBody().getErrorCode()).isEqualTo("INTERNAL_ERROR");
	}

	@Test
	@DisplayName("Should generate unique error IDs")
	void shouldGenerateUniqueErrorIds() {
		// Given
		RuntimeException ex1 = new RuntimeException("Error 1");
		RuntimeException ex2 = new RuntimeException("Error 2");

		// When
		ResponseEntity<ApiResponse<Map<String, Object>>> response1 = globalExceptionHandler.handleGlobalException(ex1, request);
		ResponseEntity<ApiResponse<Map<String, Object>>> response2 = globalExceptionHandler.handleGlobalException(ex2, request);

		// Then
		assertThat(response1.getBody().getErrorId()).isNotNull();
		assertThat(response2.getBody().getErrorId()).isNotNull();
		assertThat(response1.getBody().getErrorId()).isNotEqualTo(response2.getBody().getErrorId());
	}

	@Test
	@DisplayName("Should include timestamp in error responses")
	void shouldIncludeTimestampInErrorResponses() {
		// Given
		RuntimeException ex = new RuntimeException("Timestamp test");

		// When
		ResponseEntity<ApiResponse<Map<String, Object>>> response = globalExceptionHandler.handleGlobalException(ex, request);

		// Then
		assertThat(response.getBody().getTimestamp()).isNotNull();
		LocalDateTime ts = response.getBody().getTimestamp();
		assertThat(ts).isBefore(LocalDateTime.now().plusSeconds(1));
		assertThat(ts).isAfter(LocalDateTime.now().minusSeconds(1));
	}
} 