package com.biomedilab.common.specification.operation;

import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Expression;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;

public class DoubleGreaterThanEqualOperation implements Operation {

    @Override
    public Predicate apply(Root<?> root, CriteriaQuery<?> query, CriteriaBuilder builder,
    @SuppressWarnings("unchecked")
        Object value, Expression<?> expression) {
        return builder.greaterThanOrEqualTo((Expression<Double>) expression,
            Double.valueOf(value.toString()));
    }
}
