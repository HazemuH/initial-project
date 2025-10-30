package com.biomedilab.common.web.wrapper;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

/**
 * Response Service (Wrapper Implementation)
 * Alternative response handling implementation - not used by default
 * The main ResponseService is in com.biomedilab.common.web.service.ResponseService
 */
@Slf4j
@RequiredArgsConstructor
public class ResponseService {

    /**
     * Create success response with data
     * 
     * @param data response data
     * @param <T> data type
     * @return ResponseEntity with success response
     */
    public <T> ResponseEntity<ApiResponse<T>> success(T data) {
        ApiResponse<T> response = ApiResponse.success(data);
        return ResponseEntity.ok(response);
    }

    /**
     * Create success response with custom message
     * 
     * @param data response data
     * @param message success message
     * @param <T> data type
     * @return ResponseEntity with success response
     */
    public <T> ResponseEntity<ApiResponse<T>> success(T data, String message) {
        ApiResponse<T> response = ApiResponse.success(data, message);
        return ResponseEntity.ok(response);
    }

    /**
     * Create success response without data
     * 
     * @param message success message
     * @return ResponseEntity with success response
     */
    public ResponseEntity<ApiResponse<Void>> success(String message) {
        ApiResponse<Void> response = ApiResponse.success(null, message);
        return ResponseEntity.ok(response);
    }

    /**
     * Create success response without data
     * 
     * @return ResponseEntity with success response
     */
    public ResponseEntity<ApiResponse<Void>> success() {
        ApiResponse<Void> response = ApiResponse.success(null);
        return ResponseEntity.ok(response);
    }

    /**
     * Create error response
     * 
     * @param error error details
     * @param <T> data type
     * @return ResponseEntity with error response
     */
    public <T> ResponseEntity<ApiResponse<T>> error(ApiError error) {
        ApiResponse<T> response = ApiResponse.error(error.getMessage());
        return ResponseEntity.badRequest().body(response);
    }

    /**
     * Create error response with custom status
     * 
     * @param error error details
     * @param status HTTP status
     * @param <T> data type
     * @return ResponseEntity with error response
     */
    public <T> ResponseEntity<ApiResponse<T>> error(ApiError error, HttpStatus status) {
        ApiResponse<T> response = ApiResponse.error(error.getMessage());
        return ResponseEntity.status(status).body(response);
    }

    /**
     * Create error response with error code and message
     * 
     * @param code error code
     * @param message error message
     * @param <T> data type
     * @return ResponseEntity with error response
     */
    public <T> ResponseEntity<ApiResponse<T>> error(String code, String message) {
        ApiError error = ApiError.builder()
            .code(code)
            .message(message)
            .build();
        return error(error);
    }

    /**
     * Create error response with error code, message, and details
     * 
     * @param code error code
     * @param message error message
     * @param details error details
     * @param <T> data type
     * @return ResponseEntity with error response
     */
    public <T> ResponseEntity<ApiResponse<T>> error(String code, String message, String details) {
        ApiError error = ApiError.builder()
            .code(code)
            .message(message)
            .details(details)
            .build();
        return error(error);
    }

    /**
     * Create not found response
     * 
     * @param message not found message
     * @param <T> data type
     * @return ResponseEntity with not found response
     */
    public <T> ResponseEntity<ApiResponse<T>> notFound(String message) {
        ApiError error = ApiError.builder()
            .code("NOT_FOUND")
            .message(message)
            .build();
        return error(error, HttpStatus.NOT_FOUND);
    }

    /**
     * Create unauthorized response
     * 
     * @param message unauthorized message
     * @param <T> data type
     * @return ResponseEntity with unauthorized response
     */
    public <T> ResponseEntity<ApiResponse<T>> unauthorized(String message) {
        ApiError error = ApiError.builder()
            .code("UNAUTHORIZED")
            .message(message)
            .build();
        return error(error, HttpStatus.UNAUTHORIZED);
    }

    /**
     * Create forbidden response
     * 
     * @param message forbidden message
     * @param <T> data type
     * @return ResponseEntity with forbidden response
     */
    public <T> ResponseEntity<ApiResponse<T>> forbidden(String message) {
        ApiError error = ApiError.builder()
            .code("FORBIDDEN")
            .message(message)
            .build();
        return error(error, HttpStatus.FORBIDDEN);
    }

    /**
     * Create internal server error response
     * 
     * @param message error message
     * @param <T> data type
     * @return ResponseEntity with internal server error response
     */
    public <T> ResponseEntity<ApiResponse<T>> internalError(String message) {
        ApiError error = ApiError.builder()
            .code("INTERNAL_ERROR")
            .message(message)
            .build();
        return error(error, HttpStatus.INTERNAL_SERVER_ERROR);
    }

    /**
     * Create validation error response
     * 
     * @param message validation message
     * @param details validation details
     * @param <T> data type
     * @return ResponseEntity with validation error response
     */
    public <T> ResponseEntity<ApiResponse<T>> validationError(String message, String details) {
        ApiError error = ApiError.builder()
            .code("VALIDATION_ERROR")
            .message(message)
            .details(details)
            .build();
        return error(error, HttpStatus.BAD_REQUEST);
    }
} 