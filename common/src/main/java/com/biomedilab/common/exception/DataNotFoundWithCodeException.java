package com.biomedilab.common.exception;

import com.biomedilab.common.error.CommonErrorCode;

import java.util.Optional;

public class DataNotFoundWithCodeException extends DataNotFoundException {

    private final String code;

    public DataNotFoundWithCodeException(Class<?> clazz, String code) {
        super(Optional.ofNullable(clazz).map(Class::getSimpleName).orElse("Data") + " Not Found with Code: " + code,
            CommonErrorCode.DATA_NOT_FOUND_WITH_CODE, clazz);
        this.code = code;
    }

    public String getCode() {
        return code;
    }
}
