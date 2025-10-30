package com.biomedilab.common.exception;

import com.biomedilab.common.error.ErrorCode;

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
