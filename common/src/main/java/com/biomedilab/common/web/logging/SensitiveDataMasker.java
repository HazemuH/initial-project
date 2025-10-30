package com.biomedilab.common.web.logging;

public final class SensitiveDataMasker {
    private SensitiveDataMasker() {}

    public static String mask(String value) {
        if (value == null) return null;
        int len = value.length();
        if (len <= 4) return "****";
        return "****" + value.substring(Math.max(0, len - 4));
    }
}


