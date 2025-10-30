package com.biomedilab.common.specification.operation;

import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Expression;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class LocalDateTimeGreaterThanEqualOperation implements Operation {

    @Override
    public Predicate apply(Root<?> root, CriteriaQuery<?> query, CriteriaBuilder builder, Object value,
    @SuppressWarnings("unchecked")
        Expression<?> expression) {
        return builder.greaterThanOrEqualTo((Expression<LocalDateTime>) expression,
            LocalDateTime.parse(value.toString(), DateTimeFormatter.ISO_DATE_TIME));
    }
}