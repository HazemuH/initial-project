package com.bmi.bot.gateway.common.exception;

import com.bmi.common.web.wrapper.ApiResponse;
import com.bmi.bot.gateway.common.monitoring.SecurityMetrics;
import com.bmi.bot.gateway.common.security.DataMaskingService;
import com.bmi.bot.gateway.common.security.ThreatDetectionService;
import com.bmi.bot.gateway.common.util.SecurityUtils;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.LockedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.validation.FieldError;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.NoHandlerFoundException;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Global Exception Handler for centralized error handling
 * Ensures consistent error responses and prevents information leakage
 */
@Slf4j
@RestControllerAdvice
@RequiredArgsConstructor
public class GlobalExceptionHandler {
	
	private final SecurityMetrics securityMetrics;
	private final ThreatDetectionService threatDetectionService;
	private final DataMaskingService dataMaskingService;
	
	@Value("${app.debug:false}")
	private boolean debugMode;
	
	@Value("${app.environment:production}")
	private String environment;
	
	/**
	 * Handle validation errors
	 */
	@ExceptionHandler(MethodArgumentNotValidException.class)
	public ResponseEntity<ApiResponse<Map<String, String>>> handleValidationExceptions(
			MethodArgumentNotValidException ex, HttpServletRequest request) {
		
		Map<String, String> errors = new HashMap<>();
		ex.getBindingResult().getAllErrors().forEach((error) -> {
			String fieldName = ((FieldError) error).getField();
			String errorMessage = error.getDefaultMessage();
			errors.put(fieldName, errorMessage);
		});
		
		String errorId = generateErrorId();
		log.warn("Validation error [{}] - Path: {}, Errors: {}", 
			errorId, request.getRequestURI(), errors);
		
		ApiResponse<Map<String, String>> body = ApiResponse.<Map<String, String>>builder()
			.success(false)
			.message("Validation failed")
			.data(errors)
			.errorCode("VALIDATION_ERROR")
			.errorId(errorId)
			.timestamp(LocalDateTime.now())
			.build();
		return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(body);
	}
	
	/**
	 * Handle constraint violation errors
	 */
	@ExceptionHandler(ConstraintViolationException.class)
	public ResponseEntity<ApiResponse<Map<String, String>>> handleConstraintViolationException(
			ConstraintViolationException ex, HttpServletRequest request) {
		
		Map<String, String> errors = ex.getConstraintViolations().stream()
			.collect(Collectors.toMap(
				violation -> violation.getPropertyPath().toString(),
				ConstraintViolation::getMessage,
				(existing, replacement) -> existing
			));
		
		String errorId = generateErrorId();
		log.warn("Constraint violation [{}] - Path: {}, Errors: {}", 
			errorId, request.getRequestURI(), errors);
		
		ApiResponse<Map<String, String>> body = ApiResponse.<Map<String, String>>builder()
			.success(false)
			.message("Constraint violation")
			.data(errors)
			.errorCode("CONSTRAINT_VIOLATION")
			.errorId(errorId)
			.timestamp(LocalDateTime.now())
			.build();
		return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(body);
	}
	
	/**
	 * Handle authentication errors
	 */
	@ExceptionHandler(AuthenticationException.class)
	public ResponseEntity<ApiResponse<Void>> handleAuthenticationException(
			AuthenticationException ex, HttpServletRequest request) {
		
		String errorId = generateErrorId();
		String clientIp = SecurityUtils.getClientIpAddress(request);
		String message = "Authentication failed";
		String errorCode = "AUTH_FAILED";
		
		if (ex instanceof BadCredentialsException) {
			message = "Invalid credentials";
			errorCode = "BAD_CREDENTIALS";
			threatDetectionService.reportAuthenticationFailure("unknown", clientIp, "BadCredentials");
		} else if (ex instanceof LockedException) {
			message = "Account is locked";
			errorCode = "ACCOUNT_LOCKED";
		} else if (ex instanceof DisabledException) {
			message = "Account is disabled";
			errorCode = "ACCOUNT_DISABLED";
		}
		
		log.warn("Authentication error [{}] - Type: {}, IP: {}, Path: {}", 
			errorId, ex.getClass().getSimpleName(), clientIp, request.getRequestURI());
		
		securityMetrics.recordAuthFailure(errorCode);
		
		ApiResponse<Void> body = ApiResponse.<Void>builder()
			.success(false)
			.message(message)
			.errorCode(errorCode)
			.errorId(errorId)
			.timestamp(LocalDateTime.now())
			.build();
		return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(body);
	}
	
	/**
	 * Handle access denied errors
	 */
	@ExceptionHandler(AccessDeniedException.class)
	public ResponseEntity<ApiResponse<Void>> handleAccessDeniedException(
			AccessDeniedException ex, HttpServletRequest request) {
		
		String errorId = generateErrorId();
		String clientIp = SecurityUtils.getClientIpAddress(request);
		
		log.warn("Access denied [{}] - IP: {}, Path: {}, Method: {}", 
			errorId, clientIp, request.getRequestURI(), request.getMethod());
		
		securityMetrics.recordApiForbidden(request.getRequestURI());
		threatDetectionService.reportUnauthorizedAccess(clientIp, request.getRequestURI());
		
		ApiResponse<Void> body = ApiResponse.<Void>builder()
			.success(false)
			.message("Access denied")
			.errorCode("ACCESS_DENIED")
			.errorId(errorId)
			.timestamp(LocalDateTime.now())
			.build();
		return ResponseEntity.status(HttpStatus.FORBIDDEN).body(body);
	}
	
	/**
	 * Handle data integrity violations
	 */
	@ExceptionHandler(DataIntegrityViolationException.class)
	public ResponseEntity<ApiResponse<Void>> handleDataIntegrityViolationException(
			DataIntegrityViolationException ex, HttpServletRequest request) {
		
		String errorId = generateErrorId();
		String message = "Data integrity violation";
		
		// Don't expose database details in production
		if (debugMode && ex.getMessage() != null) {
			if (ex.getMessage().contains("Duplicate entry")) {
				message = "Duplicate entry found";
			} else if (ex.getMessage().contains("foreign key constraint")) {
				message = "Related data constraint violation";
			}
		}
		
		log.error("Data integrity violation [{}] - Path: {}, Error: {}", 
			errorId, request.getRequestURI(), ex.getMessage());
		
		ApiResponse<Void> body = ApiResponse.<Void>builder()
			.success(false)
			.message(message)
			.errorCode("DATA_INTEGRITY_VIOLATION")
			.errorId(errorId)
			.timestamp(LocalDateTime.now())
			.build();
		return ResponseEntity.status(HttpStatus.CONFLICT).body(body);
	}
	
	/**
	 * Handle method not supported
	 */
	@ExceptionHandler(HttpRequestMethodNotSupportedException.class)
	public ResponseEntity<ApiResponse<Map<String, Object>>> handleMethodNotSupported(
			HttpRequestMethodNotSupportedException ex, HttpServletRequest request) {
		
		String errorId = generateErrorId();
		
		Map<String, Object> details = new HashMap<>();
		details.put("method", ex.getMethod());
		details.put("supportedMethods", ex.getSupportedMethods());
		
		log.warn("Method not supported [{}] - Path: {}, Method: {}", 
			errorId, request.getRequestURI(), ex.getMethod());
		
		ApiResponse<Map<String, Object>> body = ApiResponse.<Map<String, Object>>builder()
			.success(false)
			.message("Method not supported")
			.data(details)
			.errorCode("METHOD_NOT_ALLOWED")
			.errorId(errorId)
			.timestamp(LocalDateTime.now())
			.build();
		return ResponseEntity.status(HttpStatus.METHOD_NOT_ALLOWED).body(body);
	}
	
	/**
	 * Handle no handler found (404)
	 */
	@ExceptionHandler(NoHandlerFoundException.class)
	public ResponseEntity<ApiResponse<Void>> handleNoHandlerFoundException(
			NoHandlerFoundException ex, HttpServletRequest request) {
		
		String errorId = generateErrorId();
		
		log.warn("No handler found [{}] - Method: {}, URL: {}", 
			errorId, ex.getHttpMethod(), ex.getRequestURL());
		
		ApiResponse<Void> body = ApiResponse.<Void>builder()
			.success(false)
			.message("Resource not found")
			.errorCode("NOT_FOUND")
			.errorId(errorId)
			.timestamp(LocalDateTime.now())
			.build();
		return ResponseEntity.status(HttpStatus.NOT_FOUND).body(body);
	}
	
	/**
	 * Handle malformed JSON
	 */
	@ExceptionHandler(HttpMessageNotReadableException.class)
	public ResponseEntity<ApiResponse<Void>> handleHttpMessageNotReadable(
			HttpMessageNotReadableException ex, HttpServletRequest request) {
		
		String errorId = generateErrorId();
		
		log.warn("Malformed request [{}] - Path: {}", errorId, request.getRequestURI());
		
		ApiResponse<Void> body = ApiResponse.<Void>builder()
			.success(false)
			.message("Malformed request body")
			.errorCode("MALFORMED_REQUEST")
			.errorId(errorId)
			.timestamp(LocalDateTime.now())
			.build();
		return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(body);
	}
	
	/**
	 * Handle custom business exceptions
	 */
	@ExceptionHandler(BusinessException.class)
	public ResponseEntity<ApiResponse<Void>> handleBusinessException(
			BusinessException ex, HttpServletRequest request) {
		
		String errorId = generateErrorId();
		
		log.warn("Business exception [{}] - Code: {}, Message: {}, Path: {}", 
			errorId, ex.getErrorCode(), ex.getMessage(), request.getRequestURI());
		
		ApiResponse<Void> body = ApiResponse.<Void>builder()
			.success(false)
			.message(ex.getMessage())
			.errorCode(ex.getErrorCode())
			.errorId(errorId)
			.timestamp(LocalDateTime.now())
			.build();
		return ResponseEntity.status(ex.getHttpStatus()).body(body);
	}
	
	/**
	 * Handle all other exceptions
	 */
	@ExceptionHandler(Exception.class)
	public ResponseEntity<ApiResponse<Map<String, Object>>> handleGlobalException(
			Exception ex, HttpServletRequest request) {
		
		String errorId = generateErrorId();
		String clientIp = SecurityUtils.getClientIpAddress(request);
		
		// Log full stack trace
		log.error("Unexpected error [{}] - IP: {}, Path: {}, Method: {}", 
			errorId, clientIp, request.getRequestURI(), request.getMethod(), ex);
		
		// Check for suspicious patterns
		if (isSuspiciousException(ex)) {
			threatDetectionService.reportSuspiciousActivity(clientIp, "Suspicious exception", 
				Map.of("errorType", ex.getClass().getSimpleName(), 
				       "path", request.getRequestURI()));
		}
		
		Map<String, Object> debugInfo = null;
		if (debugMode && !"production".equalsIgnoreCase(environment)) {
			debugInfo = new HashMap<>();
			debugInfo.put("exception", ex.getClass().getSimpleName());
			debugInfo.put("message", ex.getMessage());
			// Never include stack trace in production
		}
		
		ApiResponse<Map<String, Object>> body = ApiResponse.<Map<String, Object>>builder()
			.success(false)
			.message("An error occurred processing your request")
			.data(debugInfo)
			.errorCode("INTERNAL_ERROR")
			.errorId(errorId)
			.timestamp(LocalDateTime.now())
			.build();
		return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(body);
	}
	
	/**
	 * Generate unique error ID for tracking
	 */
	private String generateErrorId() {
		return UUID.randomUUID().toString();
	}
	
	/**
	 * Check if exception pattern is suspicious
	 */
	private boolean isSuspiciousException(Exception ex) {
		String message = ex.getMessage();
		if (message == null) {
			return false;
		}
		
		message = message.toLowerCase();
		return message.contains("script") || 
		       message.contains("union select") ||
		       message.contains("drop table") ||
		       message.contains("../") ||
		       message.contains("\\x") ||
		       message.contains("%00");
	}
} 