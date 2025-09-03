package com.bmi.common.web.service;

import com.bmi.common.web.wrapper.ApiError;
import com.bmi.common.web.wrapper.ApiResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import jakarta.servlet.http.HttpServletRequest;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Service for creating standardized API responses
 */
@Service
public class ResponseService {

    /**
     * Create a successful response with data
     */
    public <T> ApiResponse<T> success(T data) {
        return ApiResponse.success(data);
    }

    /**
     * Create a successful response with message
     */
    public <T> ApiResponse<T> success(String message) {
        return ApiResponse.success(message);
    }

    /**
     * Create a successful response with data and message
     */
    public <T> ApiResponse<T> success(T data, String message) {
        return ApiResponse.success(data, message);
    }

    /**
     * Create an error response
     */
    @SuppressWarnings("unchecked")
    public <T> ApiResponse<T> error(String message) {
        return (ApiResponse<T>) ApiResponse.error(message)
            .withPath(getCurrentPath())
            .withCorrelationId(getCorrelationId());
    }

    /**
     * Create an error response with validation errors
     */
    @SuppressWarnings("unchecked")
    public <T> ApiResponse<T> error(String message, List<ApiError> errors) {
        return (ApiResponse<T>) ApiResponse.error(message, errors)
            .withPath(getCurrentPath())
            .withCorrelationId(getCorrelationId());
    }

    /**
     * Create an error response from binding result
     */
    @SuppressWarnings("unchecked")
    public <T> ApiResponse<T> error(String message, BindingResult bindingResult) {
        List<ApiError> errors = bindingResult.getFieldErrors().stream()
            .map(this::mapFieldError)
            .collect(Collectors.toList());
        
        return (ApiResponse<T>) ApiResponse.error(message, errors)
            .withPath(getCurrentPath())
            .withCorrelationId(getCorrelationId());
    }

    /**
     * Create a validation error response
     */
    public <T> ApiResponse<T> validationError(String message, BindingResult bindingResult) {
        return error("Validation failed: " + message, bindingResult);
    }

    /**
     * Create a not found error response
     */
    public <T> ApiResponse<T> notFound(String resource, String identifier) {
        String message = String.format("%s with identifier '%s' not found", resource, identifier);
        return error(message);
    }

    /**
     * Create an unauthorized error response
     */
    public <T> ApiResponse<T> unauthorized(String message) {
        return error("Unauthorized: " + message);
    }

    /**
     * Create a forbidden error response
     */
    public <T> ApiResponse<T> forbidden(String message) {
        return error("Forbidden: " + message);
    }

    /**
     * Create a bad request error response
     */
    public <T> ApiResponse<T> badRequest(String message) {
        return error("Bad Request: " + message);
    }

    /**
     * Create an internal server error response
     */
    public <T> ApiResponse<T> internalError(String message) {
        return error("Internal Server Error: " + message);
    }

    /**
     * Convert ApiResponse to ResponseEntity using OK for success and mapped error codes for failures
     */
    public <T> ResponseEntity<ApiResponse<T>> toResponse(ApiResponse<T> result) {
        return toResponse(result, HttpStatus.OK, null);
    }

    /**
     * Convert ApiResponse to ResponseEntity with custom success status and optional default error status
     */
    public <T> ResponseEntity<ApiResponse<T>> toResponse(ApiResponse<T> result, HttpStatus successStatus) {
        return toResponse(result, successStatus, null);
    }

    /**
     * Convert ApiResponse to ResponseEntity with custom success status and default error fallback
     */
    public <T> ResponseEntity<ApiResponse<T>> toResponse(ApiResponse<T> result, HttpStatus successStatus, HttpStatus defaultErrorStatus) {
        if (result == null) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(internalError("Null response"));
        }
        try {
            Boolean isSuccess = (Boolean) ApiResponse.class.getMethod("getSuccess").invoke(result);
            if (Boolean.TRUE.equals(isSuccess)) {
                return ResponseEntity.status(successStatus != null ? successStatus : HttpStatus.OK).body(result);
            }
            String errorCode = null;
            try {
                Object code = ApiResponse.class.getMethod("getErrorCode").invoke(result);
                errorCode = code != null ? String.valueOf(code) : null;
            } catch (Exception ignore) {
                // ignore if ApiResponse has no errorCode accessor
            }
            HttpStatus status = mapErrorStatus(errorCode, defaultErrorStatus);
            return ResponseEntity.status(status).body(result);
        } catch (Exception e) {
            // Fallback if reflection fails
            return ResponseEntity.status(HttpStatus.OK).body(result);
        }
    }

    private HttpStatus mapErrorStatus(String errorCode, HttpStatus defaultErrorStatus) {
        if (defaultErrorStatus != null) return defaultErrorStatus;
        if (errorCode == null) return HttpStatus.BAD_REQUEST;
        String code = errorCode.toUpperCase();
        switch (code) {
            case "UNAUTHORIZED":
            case "AUTH_FAILED":
            case "BAD_CREDENTIALS":
                return HttpStatus.UNAUTHORIZED;
            case "ACCESS_DENIED":
                return HttpStatus.FORBIDDEN;
            case "NOT_FOUND":
                return HttpStatus.NOT_FOUND;
            case "CONFLICT":
            case "DATA_INTEGRITY_VIOLATION":
                return HttpStatus.CONFLICT;
            case "VALIDATION_ERROR":
            case "MALFORMED_REQUEST":
            case "CONSTRAINT_VIOLATION":
                return HttpStatus.BAD_REQUEST;
            case "RATE_LIMITED":
                return HttpStatus.TOO_MANY_REQUESTS;
            case "INTERNAL_ERROR":
                return HttpStatus.INTERNAL_SERVER_ERROR;
            default:
                return HttpStatus.BAD_REQUEST;
        }
    }

    /**
     * Map Spring validation field error to ApiError
     */
    private ApiError mapFieldError(FieldError fieldError) {
        return ApiError.fieldError(
            fieldError.getField(),
            fieldError.getDefaultMessage(),
            fieldError.getRejectedValue()
        );
    }

    /**
     * Get current request path
     */
    private String getCurrentPath() {
        try {
            ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            if (attributes != null) {
                HttpServletRequest request = attributes.getRequest();
                return request.getRequestURI();
            }
        } catch (Exception e) {
            // Ignore errors in getting path
        }
        return null;
    }

    /**
     * Get correlation ID from request header
     */
    private String getCorrelationId() {
        try {
            ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            if (attributes != null) {
                HttpServletRequest request = attributes.getRequest();
                return request.getHeader("X-Correlation-ID");
            }
        } catch (Exception e) {
            // Ignore errors in getting correlation ID
        }
        return null;
    }
} 