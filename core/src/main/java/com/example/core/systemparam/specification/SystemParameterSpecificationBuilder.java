package com.example.core.systemparam.specification;

import com.example.core.systemparam.entity.SystemParameter;
import com.example.common.specification.annotation.QueryCriteria;
import com.example.common.specification.annotation.QueryCriterion;
import com.example.common.specification.annotation.QuerySpecificationBuilder;
import com.example.common.specification.builder.EntitySpecificationBuilder;
import com.example.common.specification.criteria.SingleCriterion;
import com.example.common.specification.operation.Operator;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;

@QuerySpecificationBuilder
public interface SystemParameterSpecificationBuilder extends EntitySpecificationBuilder<SystemParameter> {

    @QueryCriteria({
        @QueryCriterion(key = "key", operator = Operator.LIKE),
        @QueryCriterion(key = "type", operator = Operator.EQUAL),
        @QueryCriterion(key = "active", operator = Operator.EQUAL)
    })
    @Override
    Predicate searchEqual(Root<SystemParameter> root, CriteriaQuery<?> query, CriteriaBuilder builder, SingleCriterion criterion);
}


