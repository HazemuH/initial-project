package com.biomedilab.common.specification.operation;

import java.util.HashMap;
import java.util.Map;

public enum SearchOperation {
    EQUAL(":"), GREATER_THAN_OR_EQUAL(">"), LESS_THAN_OR_EQUAL("<");

    private static final Map<String, SearchOperation> OPERATIONS = new HashMap<>();

    static {
        for (SearchOperation operation : values()) {
            OPERATIONS.put(operation.getValue(), operation);
        }
    }

    private final String value;

    SearchOperation(String value) {
        this.value = value;
    }

    public static SearchOperation getOperation(String input) {
        return OPERATIONS.get(input);
    }

    public String getValue() {
        return value;
    }

}