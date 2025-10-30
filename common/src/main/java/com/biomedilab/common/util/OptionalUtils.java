package com.biomedilab.common.util;

import org.springframework.util.ClassUtils;

import java.util.Optional;

public abstract class OptionalUtils {

    public static <T> Optional<T> cast(Class<T> type, Object value) {
        return Optional.ofNullable(value)
            .filter(object -> ClassUtils.isAssignableValue(type, object))
            .map(type::cast);
    }
}
