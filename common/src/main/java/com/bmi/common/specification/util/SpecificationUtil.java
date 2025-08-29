package com.bmi.common.specification.util;

import com.bmi.common.error.CommonErrorCode;
import com.bmi.common.exception.ApplicationException;
import com.bmi.common.specification.executor.DefaultOperationExecutor;
import com.bmi.common.specification.executor.OperationExecutorWrapper;
import com.bmi.common.specification.operation.Operator;

import jakarta.persistence.criteria.Expression;
import jakarta.persistence.criteria.Path;
import jakarta.persistence.criteria.Root;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

public final class SpecificationUtil {

    private static final int SINGLE_ELEMENT = 1;

    private SpecificationUtil() {
    }

    public static void addDataTrusteeExecutor(OperationExecutorWrapper executor,
        String firstAttribute, String... otherAttributes) {
        executor.putEqualExecutor("id",
            DefaultOperationExecutor.<String>buildExecutor(Operator.EQUAL, "id"));
    }

    private static String[] buildExpression(String[] otherAttributes, String... paths) {
        List<String> keys = new ArrayList<>();
        keys.addAll(Arrays.asList(otherAttributes));
        keys.addAll(Arrays.asList(paths));
        return keys.toArray(new String[keys.size()]);
    }

    public static Boolean castToBoolean(Object value) {
        if (value.toString().equalsIgnoreCase(Boolean.TRUE.toString())) {
            return true;
        } else if (value.toString().equalsIgnoreCase(Boolean.FALSE.toString())) {
            return false;
        } else {
            throw new ApplicationException(CommonErrorCode.INVALID_SEARCH_CRITERIA,
                "Invalid Search Criterion");
        }
    }

    public static List<Long> convertValueToListOfLong(Object value) {
        List<String> parts = convertValueToListOfString(value);
        return parts.stream().map(Long::valueOf).collect(Collectors.toList());
    }

    public static List<Boolean> convertValueToListOfBoolean(Object value) {
        List<String> parts = convertValueToListOfString(value);
        return parts.stream().map(Boolean::valueOf).collect(Collectors.toList());
    }

    public static List<LocalDate> convertValueToLocalDateOfString(Object value) {
        List<String> parts = convertValueToListOfString(value);
        return parts.stream()
            .map(part -> LocalDate.parse(part, DateTimeFormatter.ISO_DATE))
            .collect(Collectors.toList());
    }

    public static List<String> convertValueToListOfString(Object value) {
        return Arrays.asList(value.toString().split(";"));
    }

    public static <T> Expression<T> getExpression(Root<?> root, List<String> keys) {
        if (keys.size() == SINGLE_ELEMENT) {
            return root.get(keys.get(0));
        }

        Path<?> path;
        path = root.get(keys.get(0));
        for (int i = 1; i < keys.size() - 1; i++) {
            path = path.get(keys.get(i));
        }
        return path.get(keys.get(keys.size() - 1));
    }

    public static String likePattern(Object value) {
        return "%" + value.toString() + "%";
    }
}
