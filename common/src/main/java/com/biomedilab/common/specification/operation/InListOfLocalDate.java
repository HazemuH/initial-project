package com.biomedilab.common.specification.operation;

import com.biomedilab.common.specification.util.SpecificationUtil;

import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Expression;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import java.time.LocalDate;
import java.util.List;

public class InListOfLocalDate implements Operation {

    @Override
    public Predicate apply(Root<?> root, CriteriaQuery<?> query, CriteriaBuilder builder,
        Object value, Expression<?> expression) {
        List<LocalDate> values = SpecificationUtil.convertValueToLocalDateOfString(value);
        return expression.in(values);
    }
}
