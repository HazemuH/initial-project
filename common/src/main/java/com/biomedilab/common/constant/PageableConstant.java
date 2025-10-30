package com.biomedilab.common.constant;

public final class PageableConstant {

    public static final int DEFAULT_PAGE = 0;

    public static final int DEFAULT_SIZE = Integer.MAX_VALUE;

    private static final String [] DEFAULT_PROPERTIES = {"updatedDate", "id"};

    private PageableConstant() {
        // This constructor is intentionally empty. Nothing special is needed here.
    }

    public static String[] getDefaultProperties() {
        return DEFAULT_PROPERTIES.clone();
    }
}
