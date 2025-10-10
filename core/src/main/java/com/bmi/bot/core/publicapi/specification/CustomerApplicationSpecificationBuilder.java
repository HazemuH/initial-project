package com.bmi.bot.core.publicapi.specification;

import com.bmi.bot.core.publicapi.entity.CustomerApplication;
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
public interface CustomerApplicationSpecificationBuilder extends EntitySpecificationBuilder<CustomerApplication> {

    @QueryCriteria({
        @QueryCriterion(key = "categoryCode", operator = Operator.EQUAL),
        @QueryCriterion(key = "status", operator = Operator.EQUAL),
        @QueryCriterion(key = "applicationNo", operator = Operator.LIKE)
    })
    @Override
    Predicate searchEqual(Root<CustomerApplication> root, CriteriaQuery<?> query, CriteriaBuilder builder, SingleCriterion criterion);

    @QueryCriteria({
        @QueryCriterion(key = "createdAt", operator = Operator.DATE_GREATER_THAN_EQUAL),
        @QueryCriterion(key = "updatedAt", operator = Operator.DATE_GREATER_THAN_EQUAL)
    })
    @Override
    Predicate searchGreaterThanOrEqualTo(Root<CustomerApplication> root, CriteriaQuery<?> query, CriteriaBuilder builder, SingleCriterion criterion);

    @QueryCriteria({
        @QueryCriterion(key = "createdAt", operator = Operator.DATE_LESS_THAN_EQUAL),
        @QueryCriterion(key = "updatedAt", operator = Operator.DATE_LESS_THAN_EQUAL)
    })
    @Override
    Predicate searchLessThanOrEqualTo(Root<CustomerApplication> root, CriteriaQuery<?> query, CriteriaBuilder builder, SingleCriterion criterion);
}


