package com.biomedilab.common.specification.operation;

import com.biomedilab.common.specification.util.SpecificationUtil;

import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Expression;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import java.util.List;

public class InListOfString implements Operation {

    @Override
    public Predicate apply(Root<?> root, CriteriaQuery<?> query, CriteriaBuilder builder,
        Object value, Expression<?> expression) {
        List<String> values = SpecificationUtil.convertValueToListOfString(value);
        return expression.in(values);
    }
}
