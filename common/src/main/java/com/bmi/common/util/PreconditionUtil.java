package com.bmi.common.util;

import com.bmi.common.error.ErrorCode;
import com.bmi.common.exception.ApplicationException;
import com.bmi.common.exception.DataNotFoundException;

import java.util.Optional;

public class PreconditionUtil {

    public static <T> T assertNotNull(T reference, Class<T> clazz) {
        if (reference == null) {
            throw new DataNotFoundException(clazz);
        }
        return reference;
    }

    public static <T> T assertNotNull(T reference, String message) {
        if (reference == null) {
            throw new DataNotFoundException(message);
        }
        return reference;
    }

    public static <T> T assertNotNull(T reference, ErrorCode errorCode, String message) {
        if (reference == null) {
            throw new ApplicationException(errorCode, message);
        }
        return reference;
    }

    public static <T> T assertNotNull(Optional<T> reference, Class<T> clazz) {
        if (!reference.isPresent()) {
            throw new DataNotFoundException(clazz);
        }
        return reference.get();
    }

    public static <T> T assertNotNull(Optional<T> reference, String message) {
        if (!reference.isPresent()) {
            throw new DataNotFoundException(message);
        }
        return reference.get();
    }

    public static void assertTrue(boolean expression, ErrorCode errorCode, String message, Object... args) {
        if (!expression) {
            throw new ApplicationException(errorCode, message, args);
        }
    }

    public static void assertTrueOrThrowException(boolean expression, RuntimeException exception) {
        if (!expression) {
            throw exception;
        }
    }

}
