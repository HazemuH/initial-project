package com.bmi.common.exception;

import com.bmi.common.error.ErrorCode;

public class RuntimeExceptionWithErrorCode extends RuntimeException {

    private final ErrorCode errorCode;

    public RuntimeExceptionWithErrorCode(String message, ErrorCode errorCode) {
        super(message);
        this.errorCode = errorCode;
    }

    public ErrorCode getErrorCode() {
        return errorCode;
    }
}
