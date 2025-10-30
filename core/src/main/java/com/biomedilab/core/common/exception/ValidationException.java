package com.biomedilab.core.common.exception;

import com.biomedilab.common.web.wrapper.ApiError;

import java.util.List;

public class ValidationException extends RuntimeException {
    private final List<ApiError> errors;

    public ValidationException(String message, List<ApiError> errors) {
        super(message);
        this.errors = errors;
    }

    public List<ApiError> getErrors() {
        return errors;
    }
}




