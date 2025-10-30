package com.biomedilab.common.specification.operation;

import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Expression;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class LocalDateGreaterThanEqualOperation implements Operation {

    @Override
    public Predicate apply(Root<?> root, CriteriaQuery<?> query, CriteriaBuilder builder, Object value,
    @SuppressWarnings("unchecked")
        Expression<?> expression) {
        return builder.greaterThanOrEqualTo((Expression<LocalDate>) expression,
            LocalDate.parse(value.toString(), DateTimeFormatter.ISO_DATE));
    }
}