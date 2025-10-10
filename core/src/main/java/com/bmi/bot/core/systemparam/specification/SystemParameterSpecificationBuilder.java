package com.bmi.bot.core.systemparam.specification;

import com.bmi.bot.core.systemparam.entity.SystemParameter;
import com.bmi.common.specification.annotation.QueryCriteria;
import com.bmi.common.specification.annotation.QueryCriterion;
import com.bmi.common.specification.annotation.QuerySpecificationBuilder;
import com.bmi.common.specification.builder.EntitySpecificationBuilder;
import com.bmi.common.specification.criteria.SingleCriterion;
import com.bmi.common.specification.operation.Operator;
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


