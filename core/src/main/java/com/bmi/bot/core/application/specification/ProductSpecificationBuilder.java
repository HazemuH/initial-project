package com.bmi.bot.core.application.specification;

import com.bmi.bot.core.application.entity.Product;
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

/**
 * Specification builder for Product entity
 * Provides criteria-based filtering capabilities
 */
@QuerySpecificationBuilder
public interface ProductSpecificationBuilder extends EntitySpecificationBuilder<Product> {

    @QueryCriteria({
        @QueryCriterion(key = "name", operator = Operator.LIKE),
        @QueryCriterion(key = "code", operator = Operator.LIKE),
        @QueryCriterion(key = "description", operator = Operator.LIKE),
        @QueryCriterion(key = "category", operator = Operator.EQUAL),
        @QueryCriterion(key = "isActive", operator = Operator.EQUAL),
        @QueryCriterion(key = "createdBy", operator = Operator.LIKE),
        @QueryCriterion(key = "updatedBy", operator = Operator.LIKE)
    })
    @Override
    Predicate searchEqual(Root<Product> root, CriteriaQuery<?> query, CriteriaBuilder builder, SingleCriterion criterion);

    @QueryCriteria({
        @QueryCriterion(key = "createdAt", operator = Operator.DATE_GREATER_THAN_EQUAL),
        @QueryCriterion(key = "updatedAt", operator = Operator.DATE_GREATER_THAN_EQUAL)
    })
    @Override
    Predicate searchGreaterThanOrEqualTo(Root<Product> root, CriteriaQuery<?> query, CriteriaBuilder builder,
                                         SingleCriterion criterion);

    @QueryCriteria({
        @QueryCriterion(key = "createdAt", operator = Operator.DATE_LESS_THAN_EQUAL),
        @QueryCriterion(key = "updatedAt", operator = Operator.DATE_LESS_THAN_EQUAL)
    })
    @Override
    Predicate searchLessThanOrEqualTo(Root<Product> root, CriteriaQuery<?> query, CriteriaBuilder builder,
                                      SingleCriterion criterion);
}
