package com.bmi.common.specification.executor;

import com.bmi.common.error.CommonErrorCode;
import com.bmi.common.exception.ApplicationException;
import com.bmi.common.specification.criteria.SingleCriterion;
import com.bmi.common.specification.operation.SearchOperation;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import lombok.extern.slf4j.Slf4j;

import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@Slf4j
public class OperationExecutorWrapper {

    private static final ObjectMapper MAPPER;

    static {
        MAPPER = new ObjectMapper();
        MAPPER.configure(SerializationFeature.INDENT_OUTPUT, true);
    }

    private final Map<String, OperationExecutor> equalExecutor;
    private final Map<String, OperationExecutor> greaterThanExecutor;
    private final Map<String, OperationExecutor> lessThanExecutor;

    public OperationExecutorWrapper() {
        equalExecutor = new HashMap<>();
        greaterThanExecutor = new HashMap<>();
        lessThanExecutor = new HashMap<>();
    }

    public void putEqualExecutor(String key, OperationExecutor operationExecutor) {
        equalExecutor.put(key, operationExecutor);
    }

    public void putGreaterThanExecutor(String key, OperationExecutor operationExecutor) {
        greaterThanExecutor.put(key, operationExecutor);
    }

    public void putLessThanExecutor(String key, OperationExecutor operationExecutor) {
        lessThanExecutor.put(key, operationExecutor);
    }

    public Predicate executeEqualOperation(Root<?> root, CriteriaQuery<?> query, CriteriaBuilder builder,
        SingleCriterion criterion) {
        OperationExecutor operationExecutor = getEqualExecutor(criterion.getKey());
        return operationExecutor.execute(root, query, builder, criterion.getValue());
    }

    public Predicate executeLessThanOperation(Root<?> root, CriteriaQuery<?> query, CriteriaBuilder builder,
        SingleCriterion criterion) {
        OperationExecutor operationExecutor = getLessThanEqualExecutor(criterion.getKey());
        return operationExecutor.execute(root, query, builder, criterion.getValue());
    }

    public Predicate executeGreaterThanOperation(Root<?> root, CriteriaQuery<?> query, CriteriaBuilder builder,
        SingleCriterion criterion) {
        OperationExecutor operationExecutor = getGreaterThanEqualExecutor(criterion.getKey());
        return operationExecutor.execute(root, query, builder, criterion.getValue());
    }

    public String getDescription() {
        try {
            return MAPPER.writeValueAsString(
                Arrays.asList(
                    this.getDescription(SearchOperation.EQUAL, equalExecutor),
                    this.getDescription(SearchOperation.LESS_THAN_OR_EQUAL, lessThanExecutor),
                    this.getDescription(SearchOperation.GREATER_THAN_OR_EQUAL, greaterThanExecutor)
                )
            );
        } catch (JsonProcessingException e) {
            return "";
        }
    }

    public OperationExecutor getEqualExecutor(String key) {
        return Optional.ofNullable(equalExecutor.get(key)).orElseThrow(() -> {
            log.warn(String.format("Invalid Search Criterion of key: %s with equal operation", key));
            return new ApplicationException(CommonErrorCode.INVALID_SEARCH_CRITERIA, "Invalid Search Criterion");
        });
    }

    public OperationExecutor getLessThanEqualExecutor(String key) {
        return Optional.ofNullable(lessThanExecutor.get(key)).orElseThrow(() -> {
            log.warn(String.format("Invalid Search Criterion of key: %s with less equal operation", key));
            return new ApplicationException(CommonErrorCode.INVALID_SEARCH_CRITERIA, "Invalid Search Criterion");
        });
    }

    public OperationExecutor getGreaterThanEqualExecutor(String key) {
        return Optional.ofNullable(greaterThanExecutor.get(key)).orElseThrow(() -> {
            log.warn(String.format("Invalid Search Criterion of key: %s with greater equal operation", key));
            return new ApplicationException(CommonErrorCode.INVALID_SEARCH_CRITERIA, "Invalid Search Criterion");
        });
    }

    private Map<String, Object> getDescription(SearchOperation operation, Map<String, OperationExecutor> executors) {
        Map<String, Object> description = new HashMap<>();
        description.put("operator", operation.getValue());
        description.put("keys", executors.keySet());
        return description;
    }

}

