package com.biomedilab.common.specification.executor;

import com.biomedilab.common.specification.operation.Operation;
import com.biomedilab.common.specification.operation.Operator;
import com.biomedilab.common.specification.util.SpecificationUtil;

import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Expression;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public final class DefaultOperationExecutor<T> implements OperationExecutor {

    private Operation operation;
    private List<String> attributeNames;

    private DefaultOperationExecutor() {
    }

    private DefaultOperationExecutor(Operation operation, List<String> attributeNames) {
        this();
        this.operation = operation;
        this.attributeNames = attributeNames;
    }

    public static <T> DefaultOperationExecutor<T> buildExecutor(Operator operator,
        String firstAttributeName, String... otherAttributeNames) {
        List<String> attributesNames = new ArrayList<>();
        if (firstAttributeName != null && !firstAttributeName.isEmpty()) {
            attributesNames.add(firstAttributeName);
        }
        attributesNames.addAll(Arrays.asList(otherAttributeNames));
        return new DefaultOperationExecutor<>(operator.value(), attributesNames);
    }

    public Predicate execute(Root<?> root, CriteriaQuery<?> query, CriteriaBuilder builder,
        Object value) {
        Expression<T> expression = SpecificationUtil.getExpression(root, attributeNames);
        return operation.apply(root, query, builder, value, expression);
    }

}
