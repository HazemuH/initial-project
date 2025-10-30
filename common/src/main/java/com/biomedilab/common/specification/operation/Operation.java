package com.biomedilab.common.specification.operation;

import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Expression;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;

public interface Operation {

    Predicate apply(Root<?> root, CriteriaQuery<?> query, CriteriaBuilder builder, Object value,
        Expression<?> expression);
}
