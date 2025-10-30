package com.biomedilab.common.exception;

import org.springframework.security.core.AuthenticationException;

/**
 * Base authentication exception for BIOMEDILAB API
 * Extends Spring Security's AuthenticationException for proper integration
 */
public abstract class BaseAuthenticationException extends AuthenticationException {

    private final String errorCode;
    private final String userMessage;

    protected BaseAuthenticationException(String message, String errorCode, String userMessage) {
        super(message);
        this.errorCode = errorCode;
        this.userMessage = userMessage;
    }

    protected BaseAuthenticationException(String message, String errorCode, String userMessage, Throwable cause) {
        super(message, cause);
        this.errorCode = errorCode;
        this.userMessage = userMessage;
    }

    public String getErrorCode() {
        return errorCode;
    }

    public String getUserMessage() {
        return userMessage;
    }
} 