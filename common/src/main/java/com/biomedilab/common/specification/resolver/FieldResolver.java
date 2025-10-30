package com.biomedilab.common.specification.resolver;

import com.biomedilab.common.specification.resolver.exception.ExtendedNoSuchFieldException;

import java.lang.reflect.Field;

public class FieldResolver {

    public Field resolve(String[] paths, Class<?> type) throws ExtendedNoSuchFieldException {
        Class<?> fieldType = type;
        Field field = null;
        for (String path : paths) {
            try {
                field = resolve(fieldType, path);
                fieldType = field.getType();
            } catch (NoSuchFieldException e) {
                throw new ExtendedNoSuchFieldException(e.getMessage(), paths, type);
            }
        }
        return field;
    }

    public Field resolve(Class<?> clazz, String fieldName) throws NoSuchFieldException {
        try {
            return clazz.getDeclaredField(fieldName);
        } catch (NoSuchFieldException e) {
            Class<?> superClass = clazz.getSuperclass();
            if (superClass == null) {
                throw e;
            } else {
                return resolve(superClass, fieldName);
            }
        }
    }
}
