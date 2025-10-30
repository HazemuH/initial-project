package com.biomedilab.core.common.exception;

import com.biomedilab.common.error.CommonErrorCode;
import com.biomedilab.common.error.CommonValidationErrorCode;
import com.biomedilab.common.exception.ServiceUnavailableException;
import com.biomedilab.common.web.service.ResponseService;
import com.biomedilab.common.web.wrapper.ApiError;
import com.biomedilab.common.web.wrapper.ApiResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolationException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.ResponseStatus;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@ControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

	private final ResponseService responseService = new ResponseService();

	@ExceptionHandler(MethodArgumentNotValidException.class)
	@ResponseStatus(HttpStatus.BAD_REQUEST)
	@ResponseBody
    public ApiResponse<Object> handleValidationExceptions(MethodArgumentNotValidException ex) {
		Map<String, String> errors = ex.getBindingResult().getFieldErrors().stream()
			.collect(Collectors.toMap(
				fe -> fe.getField(),
				fe -> fe.getDefaultMessage(),
				(first, second) -> first,
				HashMap::new
			));
        log.warn("Validation failed: {}", errors);
        return responseService.error("Validation failed", ex.getBindingResult());
	}

	@ExceptionHandler(ConstraintViolationException.class)
	@ResponseStatus(HttpStatus.BAD_REQUEST)
	@ResponseBody
    public ApiResponse<Object> handleConstraintViolationException(ConstraintViolationException ex) {
        log.warn("Constraint violation: {}", ex.getMessage());
        return responseService.error("Constraint violation");
	}

	@ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ApiResponse<Void>> handleDataIntegrityViolationException(DataIntegrityViolationException ex, HttpServletRequest request) {
		String root = ex.getMostSpecificCause() != null ? ex.getMostSpecificCause().getMessage() : ex.getMessage();
		ApiError error;
		if (root != null && root.contains("uq_referral_code")) {
			error = ApiError.fieldError("referralCode", "DATA_ALREADY_EXIST", "Referral code already exists");
		} else {
			error = ApiError.error("DATA_INTEGRITY_VIOLATION", "Data integrity violation");
		}
        log.warn("Data integrity violation at {}: {}", request.getRequestURI(), root);
		ApiResponse<Void> body = new ApiResponse<>();
		body.setSuccess(false);
		body.setMessage(error.getMessage());
        body.setErrors(List.of(error));
		body.setPath(request.getRequestURI());
        body.setTimestamp(LocalDateTime.now());
		return ResponseEntity.status(HttpStatus.CONFLICT).body(body);
	}

	@ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ApiResponse<Object>> handleMethodNotSupported(HttpRequestMethodNotSupportedException ex, HttpServletRequest request) {
        log.warn("Method not supported: {} {}", request.getMethod(), request.getRequestURI());
		ApiResponse<Object> resp = responseService.error("Method not supported")
			.withPath(request.getRequestURI());
		return ResponseEntity.status(HttpStatus.METHOD_NOT_ALLOWED).body(resp);
	}

	@ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponse<Object>> handleGlobalException(Exception ex, HttpServletRequest request) {
        log.error("Unhandled error at {}", request.getRequestURI(), ex);
        ApiResponse<Object> resp = responseService.error("Internal Server Error")
			.withPath(request.getRequestURI());
		return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(resp);
	}

    @ExceptionHandler(ValidationException.class)
    public ResponseEntity<ApiResponse<Object>> handleValidationException(ValidationException ex, HttpServletRequest request) {
        log.warn("Validation failed at {}: {}", request.getRequestURI(), ex.getMessage());
        ApiResponse<Object> body = responseService.error("Validation failed", ex.getErrors());
        body.setErrorCode(CommonValidationErrorCode.VALIDATION_ERROR.name());
        body.setErrorId(UUID.randomUUID().toString());
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(body);
    }

    @ExceptionHandler(ServiceUnavailableException.class)
    public ResponseEntity<ApiResponse<Object>> handleServiceUnavailable(ServiceUnavailableException ex, HttpServletRequest request) {
        log.warn("Service unavailable at {}: {}", request.getRequestURI(), ex.getMessage());
        ApiResponse<Object> body = responseService.error("Service Unavailable");
        body.setErrorCode(CommonErrorCode.SERVICE_UNAVAILABLE.name());
        body.setErrorId(UUID.randomUUID().toString());
        body.setPath(request.getRequestURI());
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(body);
    }
}
