package com.bmi.common.exception;

import com.bmi.common.error.ErrorCode;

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
