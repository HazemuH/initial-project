package com.biomedilab.common.specification.operation;

import com.biomedilab.common.specification.util.SpecificationUtil;

import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Expression;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;

public class IsNullOperation implements Operation {

    @Override
    public Predicate apply(Root<?> root, CriteriaQuery<?> query, CriteriaBuilder builder,
        Object value, Expression<?> expression) {
        if (SpecificationUtil.castToBoolean(value)) {
            return builder.isNull(expression);
        } else {
            return builder.isNotNull(expression);
        }
    }
}
