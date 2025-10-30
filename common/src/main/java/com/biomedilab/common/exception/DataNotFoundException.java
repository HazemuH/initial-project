package com.biomedilab.common.exception;

import com.biomedilab.common.error.CommonErrorCode;
import com.biomedilab.common.error.ErrorCode;

import java.util.Optional;

public class DataNotFoundException extends RuntimeExceptionWithErrorCode {

    private Class<?> clazz = null;

    public DataNotFoundException(String message, ErrorCode errorCode, Class<?> clazz) {
        super(message, errorCode);
        this.clazz = clazz;
    }

    public DataNotFoundException(String message) {
        this(message, CommonErrorCode.DATA_NOT_FOUND, null);
    }

    public DataNotFoundException(Class<?> clazz) {
        this(Optional.ofNullable(clazz).map(Class::getSimpleName).orElse("Data") + " Not Found",
            CommonErrorCode.DATA_NOT_FOUND, clazz);
    }

    public Class<?> getClazz() {
        return clazz;
    }
}
