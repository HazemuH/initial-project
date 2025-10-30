package com.biomedilab.common.specification.resolver.exception;

import java.util.Arrays;

public class ExtendedNoSuchFieldException extends NoSuchFieldException {

    private static final long serialVersionUID = 3385357970576951500L;
    private final String[] path;

    private final Class<?> clazz;

    public ExtendedNoSuchFieldException(String s, String[] path, Class<?> clazz) {
        super(s);
        this.path = path.clone();
        this.clazz = clazz;
    }

    public String[] getPath() {
        if (path != null) {
            return Arrays.copyOf(path, path.length);
        } else {
            return null;
        }
    }

    public Class<?> getClazz() {
        return clazz;
    }
}
