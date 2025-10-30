package com.biomedilab.common.specification.operation;

import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Expression;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class LocalDateEqualOperation implements Operation {

    @Override
    public Predicate apply(Root<?> root, CriteriaQuery<?> query, CriteriaBuilder builder, Object value,
        Expression<?> expression) {
        return builder
            .equal(expression, LocalDate.parse(value.toString(), DateTimeFormatter.ISO_DATE));
    }
}
