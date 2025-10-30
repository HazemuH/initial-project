package com.biomedilab.common.exception;

import com.biomedilab.common.error.CommonErrorCode;

import java.util.Optional;

public class DataNotFoundWithNameException extends DataNotFoundException {

    private final String name;

    public DataNotFoundWithNameException(Class<?> clazz, String name) {
        super(Optional.ofNullable(clazz).map(Class::getSimpleName).orElse("Data") + " Not Found with name: " + name,
            CommonErrorCode.DATA_NOT_FOUND_WITH_NAME, clazz);
        this.name = name;
    }

    public String getName() {
        return name;
    }
}
