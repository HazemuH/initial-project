package com.biomedilab.common.specification.operation;

import com.biomedilab.common.specification.util.SpecificationUtil;

import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Expression;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;

public class LikeOperation implements Operation {

    @Override
    public Predicate apply(Root<?> root, CriteriaQuery<?> query, CriteriaBuilder builder,
    @SuppressWarnings("unchecked")
        Object value, Expression<?> expression) {
        Expression<String> acceptedExpression = (Expression<String>) expression;
        return builder.like(builder.lower(acceptedExpression),
            SpecificationUtil.likePattern(value.toString().toLowerCase()));
    }

}
