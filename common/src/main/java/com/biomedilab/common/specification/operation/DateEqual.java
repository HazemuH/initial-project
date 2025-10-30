package com.biomedilab.common.specification.operation;

import com.biomedilab.common.util.LocalDateUtil;
import com.biomedilab.common.util.TimestampUtil;

import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Expression;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;

public class DateEqual implements Operation {

    @Override
    public Predicate apply(Root<?> root, CriteriaQuery<?> query, CriteriaBuilder builder,
    @SuppressWarnings("unchecked")
        Object value, Expression<?> expression) {
        return builder.between((Expression<Long>) expression,
            TimestampUtil.parse(LocalDateUtil.parse(Long.parseLong(value.toString()))),
            TimestampUtil.lastSecondOf(LocalDateUtil.parse(Long.parseLong(value.toString()))));
    }
}
