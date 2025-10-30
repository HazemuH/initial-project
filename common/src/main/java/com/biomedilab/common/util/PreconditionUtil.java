package com.biomedilab.common.util;

import java.util.Optional;

public class PreconditionUtil {

    public static <T> T assertNotNull(T reference, Class<T> clazz) {
        if (reference == null) {
            throw new IllegalArgumentException("Required reference of type " + clazz.getSimpleName() + " is null");
        }
        return reference;
    }

    public static <T> T assertNotNull(T reference, String message) {
        if (reference == null) {
            throw new IllegalArgumentException(message);
        }
        return reference;
    }

    public static <T> T assertNotNull(T reference, Object errorCode, String message) {
        if (reference == null) {
            throw new IllegalArgumentException(message);
        }
        return reference;
    }

    public static <T> T assertNotNull(Optional<T> reference, Class<T> clazz) {
        if (!reference.isPresent()) {
            throw new IllegalArgumentException("Required reference of type " + clazz.getSimpleName() + " is empty");
        }
        return reference.get();
    }

    public static <T> T assertNotNull(Optional<T> reference, String message) {
        if (!reference.isPresent()) {
            throw new IllegalArgumentException(message);
        }
        return reference.get();
    }

    public static void assertTrue(boolean expression, Object errorCode, String message, Object... args) {
        if (!expression) {
            throw new IllegalArgumentException(message);
        }
    }

    public static void assertTrueOrThrowException(boolean expression, RuntimeException exception) {
        if (!expression) {
            throw exception;
        }
    }

}
