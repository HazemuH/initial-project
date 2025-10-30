package com.biomedilab.common.constant;

public final class CommonConstant {

    public static final String CSV_SEPARATOR = ",";

    public static final int DECIMAL_SCALE = 0;

    public static final int DECIMAL_SCALE_TWO = 2;

    public static final String DATA_NOT_FOUND = "Data not found!";

    public static final String TEXT = "text";

    public static final String TINY_BLOB = "tinyblob";

    public static final String ROLLING_KEY_TEXT_ENCRYPTOR = "rollingKeyTextEncryptor";

    public static final String URL_SAFE_TEXT_ENCRYPTOR = "defaultTextEncryptor";

    private static final String CREATED_BY = "createdBy";

    private static final String CREATED_DATE = "createdDate";

    private static final String UPDATED_BY = "updatedBy";

    private static final String UPDATED_DATE = "updatedDate";

    private static final String ID = "id";

    private static final String[] DEFAULT_IGNORE_PROPERTIES = {
        CREATED_BY, CREATED_DATE, UPDATED_BY, UPDATED_DATE
    };

    private static final String[] DEFAULT_IGNORE_PROPERTIES_WITH_ID = {
        ID, CREATED_BY, CREATED_DATE, UPDATED_BY, UPDATED_DATE
    };

    private static final String[] APPROVAL_IGNORE_PROPERTIES = {
        ID, CREATED_BY, CREATED_DATE, UPDATED_BY, UPDATED_DATE, "approvalStatus", "approvalAction", "reason",
    };

    private static final String[] ACTIVE_INACTIVE_IGNORE_PROPERTIES = {
        CREATED_BY, CREATED_DATE, UPDATED_BY, UPDATED_DATE, "activatedDate", "deactivatedDate", "active",
    };

    private CommonConstant() {
        // This constructor is intentionally empty. Nothing special is needed here.
    }

    public static String[] getActiveInactiveIgnoreProperties() {
        return ACTIVE_INACTIVE_IGNORE_PROPERTIES.clone();
    }

    public static String[] getApprovalIgnoreProperties() {
        return APPROVAL_IGNORE_PROPERTIES.clone();
    }

    public static String[] getDefaultIgnoreProperties() {
        return DEFAULT_IGNORE_PROPERTIES.clone();
    }

    public static String[] getDefaultIgnorePropertiesWithId() {
        return DEFAULT_IGNORE_PROPERTIES_WITH_ID.clone();
    }
}
