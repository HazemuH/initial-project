package com.biomedilab.common.specification.operation;

import java.util.HashMap;
import java.util.Map;

public enum LogicalOperand {
    AND(","), OR("|");

    private static final Map<String, LogicalOperand> OPERATIONS = new HashMap<>();

    static {
        for (LogicalOperand operation : values()) {
            OPERATIONS.put(operation.getValue(), operation);
        }
    }

    private final String value;

    LogicalOperand(String value) {
        this.value = value;
    }

    public static LogicalOperand getOperation(String input) {
        return OPERATIONS.get(input);
    }

    public String getValue() {
        return value;
    }

}
