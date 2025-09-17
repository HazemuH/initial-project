package com.bmi.common.exception;

import com.bmi.common.error.CommonErrorCode;

public class FailedToRetrievePathException extends RuntimeExceptionWithErrorCode {

    private final String path;

    public FailedToRetrievePathException(String path) {
        super("Failed to retrieve path of " + path, CommonErrorCode.FAILED_TO_RETRIEVE_PATH);
        this.path = path;
    }

    public String getPath() {
        return path;
    }
}
