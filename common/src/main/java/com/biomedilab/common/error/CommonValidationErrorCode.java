package com.biomedilab.common.error;

public enum CommonValidationErrorCode implements ErrorCode {
    VALIDATION_ERROR,
    REQUIRED,
    FORMAT,
    MIN_LENGTH,
    MAX_LENGTH,
    MIN,
    MAX;

    private static final String CODE_PREFIX = "VAL-";

    @Override
    public String getCode() {
        return CODE_PREFIX + this.name();
    }
}


