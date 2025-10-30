package com.biomedilab.gateway.common.exception;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.springframework.http.HttpStatus;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Test class for BusinessException
 */
class BusinessExceptionTest {

    @Test
    @DisplayName("Should create BusinessException with message and error code")
    void shouldCreateBusinessExceptionWithMessageAndErrorCode() {
        // Given
        String message = "Business logic error occurred";
        String errorCode = "BUSINESS_ERROR";

        // When
        BusinessException exception = new BusinessException(message, errorCode);

        // Then
        assertThat(exception.getMessage()).isEqualTo(message);
        assertThat(exception.getErrorCode()).isEqualTo(errorCode);
        assertThat(exception.getHttpStatus()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(exception.getCause()).isNull();
    }

    @Test
    @DisplayName("Should create BusinessException with message, error code, and HTTP status")
    void shouldCreateBusinessExceptionWithMessageErrorCodeAndHttpStatus() {
        // Given
        String message = "Resource not found";
        String errorCode = "RESOURCE_NOT_FOUND";
        HttpStatus httpStatus = HttpStatus.NOT_FOUND;

        // When
        BusinessException exception = new BusinessException(message, errorCode, httpStatus);

        // Then
        assertThat(exception.getMessage()).isEqualTo(message);
        assertThat(exception.getErrorCode()).isEqualTo(errorCode);
        assertThat(exception.getHttpStatus()).isEqualTo(httpStatus);
        assertThat(exception.getCause()).isNull();
    }

    @Test
    @DisplayName("Should create BusinessException with message, error code, and cause")
    void shouldCreateBusinessExceptionWithMessageErrorCodeAndCause() {
        // Given
        String message = "Database operation failed";
        String errorCode = "DB_ERROR";
        Throwable cause = new RuntimeException("Connection timeout");

        // When
        BusinessException exception = new BusinessException(message, errorCode, cause);

        // Then
        assertThat(exception.getMessage()).isEqualTo(message);
        assertThat(exception.getErrorCode()).isEqualTo(errorCode);
        assertThat(exception.getHttpStatus()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(exception.getCause()).isEqualTo(cause);
    }

    @Test
    @DisplayName("Should create BusinessException with message, error code, HTTP status, and cause")
    void shouldCreateBusinessExceptionWithMessageErrorCodeHttpStatusAndCause() {
        // Given
        String message = "Authentication failed";
        String errorCode = "AUTH_ERROR";
        HttpStatus httpStatus = HttpStatus.UNAUTHORIZED;
        Throwable cause = new SecurityException("Invalid credentials");

        // When
        BusinessException exception = new BusinessException(message, errorCode, httpStatus, cause);

        // Then
        assertThat(exception.getMessage()).isEqualTo(message);
        assertThat(exception.getErrorCode()).isEqualTo(errorCode);
        assertThat(exception.getHttpStatus()).isEqualTo(httpStatus);
        assertThat(exception.getCause()).isEqualTo(cause);
    }

    @Test
    @DisplayName("Should handle null message")
    void shouldHandleNullMessage() {
        // Given
        String message = null;
        String errorCode = "NULL_MESSAGE";

        // When
        BusinessException exception = new BusinessException(message, errorCode);

        // Then
        assertThat(exception.getMessage()).isNull();
        assertThat(exception.getErrorCode()).isEqualTo(errorCode);
        assertThat(exception.getHttpStatus()).isEqualTo(HttpStatus.BAD_REQUEST);
    }

    @Test
    @DisplayName("Should handle null error code")
    void shouldHandleNullErrorCode() {
        // Given
        String message = "Test message";
        String errorCode = null;

        // When
        BusinessException exception = new BusinessException(message, errorCode);

        // Then
        assertThat(exception.getMessage()).isEqualTo(message);
        assertThat(exception.getErrorCode()).isNull();
        assertThat(exception.getHttpStatus()).isEqualTo(HttpStatus.BAD_REQUEST);
    }

    @Test
    @DisplayName("Should handle empty message")
    void shouldHandleEmptyMessage() {
        // Given
        String message = "";
        String errorCode = "EMPTY_MESSAGE";

        // When
        BusinessException exception = new BusinessException(message, errorCode);

        // Then
        assertThat(exception.getMessage()).isEmpty();
        assertThat(exception.getErrorCode()).isEqualTo(errorCode);
        assertThat(exception.getHttpStatus()).isEqualTo(HttpStatus.BAD_REQUEST);
    }

    @Test
    @DisplayName("Should handle empty error code")
    void shouldHandleEmptyErrorCode() {
        // Given
        String message = "Test message";
        String errorCode = "";

        // When
        BusinessException exception = new BusinessException(message, errorCode);

        // Then
        assertThat(exception.getMessage()).isEqualTo(message);
        assertThat(exception.getErrorCode()).isEmpty();
        assertThat(exception.getHttpStatus()).isEqualTo(HttpStatus.BAD_REQUEST);
    }

    @Test
    @DisplayName("Should handle different HTTP status codes")
    void shouldHandleDifferentHttpStatusCodes() {
        // Given
        String message = "Test message";
        String errorCode = "TEST_ERROR";
        HttpStatus[] statusCodes = {
            HttpStatus.OK,
            HttpStatus.CREATED,
            HttpStatus.ACCEPTED,
            HttpStatus.NO_CONTENT,
            HttpStatus.MOVED_PERMANENTLY,
            HttpStatus.FOUND,
            HttpStatus.SEE_OTHER,
            HttpStatus.NOT_MODIFIED,
            HttpStatus.TEMPORARY_REDIRECT,
            HttpStatus.PERMANENT_REDIRECT,
            HttpStatus.BAD_REQUEST,
            HttpStatus.UNAUTHORIZED,
            HttpStatus.PAYMENT_REQUIRED,
            HttpStatus.FORBIDDEN,
            HttpStatus.NOT_FOUND,
            HttpStatus.METHOD_NOT_ALLOWED,
            HttpStatus.NOT_ACCEPTABLE,
            HttpStatus.REQUEST_TIMEOUT,
            HttpStatus.CONFLICT,
            HttpStatus.GONE,
            HttpStatus.LENGTH_REQUIRED,
            HttpStatus.PRECONDITION_FAILED,
            HttpStatus.PAYLOAD_TOO_LARGE,
            HttpStatus.URI_TOO_LONG,
            HttpStatus.UNSUPPORTED_MEDIA_TYPE,
            HttpStatus.REQUESTED_RANGE_NOT_SATISFIABLE,
            HttpStatus.EXPECTATION_FAILED,
            HttpStatus.I_AM_A_TEAPOT,
            HttpStatus.UNPROCESSABLE_ENTITY,
            HttpStatus.LOCKED,
            HttpStatus.FAILED_DEPENDENCY,
            HttpStatus.TOO_EARLY,
            HttpStatus.UPGRADE_REQUIRED,
            HttpStatus.PRECONDITION_REQUIRED,
            HttpStatus.TOO_MANY_REQUESTS,
            HttpStatus.REQUEST_HEADER_FIELDS_TOO_LARGE,
            HttpStatus.UNAVAILABLE_FOR_LEGAL_REASONS,
            HttpStatus.INTERNAL_SERVER_ERROR,
            HttpStatus.NOT_IMPLEMENTED,
            HttpStatus.BAD_GATEWAY,
            HttpStatus.SERVICE_UNAVAILABLE,
            HttpStatus.GATEWAY_TIMEOUT,
            HttpStatus.HTTP_VERSION_NOT_SUPPORTED,
            HttpStatus.VARIANT_ALSO_NEGOTIATES,
            HttpStatus.INSUFFICIENT_STORAGE,
            HttpStatus.LOOP_DETECTED,
            HttpStatus.NOT_EXTENDED,
            HttpStatus.NETWORK_AUTHENTICATION_REQUIRED
        };

        // When & Then
        for (HttpStatus statusCode : statusCodes) {
            BusinessException exception = new BusinessException(message, errorCode, statusCode);
            assertThat(exception.getHttpStatus()).isEqualTo(statusCode);
        }
    }

    @Test
    @DisplayName("Should handle null cause")
    void shouldHandleNullCause() {
        // Given
        String message = "Test message";
        String errorCode = "TEST_ERROR";
        HttpStatus httpStatus = HttpStatus.BAD_REQUEST;
        Throwable cause = null;

        // When
        BusinessException exception = new BusinessException(message, errorCode, httpStatus, cause);

        // Then
        assertThat(exception.getMessage()).isEqualTo(message);
        assertThat(exception.getErrorCode()).isEqualTo(errorCode);
        assertThat(exception.getHttpStatus()).isEqualTo(httpStatus);
        assertThat(exception.getCause()).isNull();
    }

    @Test
    @DisplayName("Should handle exception chaining")
    void shouldHandleExceptionChaining() {
        // Given
        String message = "Top level error";
        String errorCode = "CHAINED_ERROR";
        HttpStatus httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
        
        RuntimeException cause1 = new RuntimeException("Cause 1");
        IllegalArgumentException cause2 = new IllegalArgumentException("Cause 2", cause1);
        Throwable cause3 = new SecurityException("Cause 3", cause2);

        // When
        BusinessException exception = new BusinessException(message, errorCode, httpStatus, cause3);

        // Then
        assertThat(exception.getMessage()).isEqualTo(message);
        assertThat(exception.getErrorCode()).isEqualTo(errorCode);
        assertThat(exception.getHttpStatus()).isEqualTo(httpStatus);
        assertThat(exception.getCause()).isEqualTo(cause3);
        assertThat(exception.getCause().getCause()).isEqualTo(cause2);
        assertThat(exception.getCause().getCause().getCause()).isEqualTo(cause1);
    }
} 