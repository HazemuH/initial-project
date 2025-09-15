package com.bmi.bot.core.product.specification;

import com.bmi.bot.core.product.entity.ProductVariant;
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
public interface ProductVariantSpecificationBuilder extends EntitySpecificationBuilder<ProductVariant> {

    @QueryCriteria({
        @QueryCriterion(key = "productCategory.id", operator = Operator.EQUAL),
        @QueryCriterion(key = "name", operator = Operator.LIKE),
        @QueryCriterion(key = "code", operator = Operator.LIKE),
        @QueryCriterion(key = "status", operator = Operator.EQUAL),
        @QueryCriterion(key = "isActive", operator = Operator.EQUAL)
    })
    @Override
    Predicate searchEqual(Root<ProductVariant> root, CriteriaQuery<?> query, CriteriaBuilder builder, SingleCriterion criterion);
}
