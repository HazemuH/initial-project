package com.example.common.exception;

import com.example.common.error.ErrorCode;

public class ServiceUnavailableException extends RuntimeException {

    private final ErrorCode errorCode;

    public ServiceUnavailableException(ErrorCode errorCode, String message) {
        super(message);
        this.errorCode = errorCode;
    }

    public ErrorCode getErrorCode() {
        return errorCode;
    }
}
