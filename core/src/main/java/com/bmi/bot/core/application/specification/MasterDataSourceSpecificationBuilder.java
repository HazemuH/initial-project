package com.bmi.bot.core.application.specification;

import com.bmi.bot.core.application.entity.MasterDataSource;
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
 * Specification builder for MasterDataSource entity
 * Provides criteria-based filtering capabilities
 */
@QuerySpecificationBuilder
public interface MasterDataSourceSpecificationBuilder extends EntitySpecificationBuilder<MasterDataSource> {

    @QueryCriteria({
        @QueryCriterion(key = "sourceName", operator = Operator.LIKE),
        @QueryCriterion(key = "sourceDescription", operator = Operator.LIKE),
        @QueryCriterion(key = "endpointUrl", operator = Operator.LIKE),
        @QueryCriterion(key = "endpointMethod", operator = Operator.EQUAL),
        @QueryCriterion(key = "cacheEnabled", operator = Operator.EQUAL),
        @QueryCriterion(key = "isActive", operator = Operator.EQUAL),
        @QueryCriterion(key = "createdBy", operator = Operator.LIKE),
        @QueryCriterion(key = "updatedBy", operator = Operator.LIKE)
    })
    @Override
    Predicate searchEqual(Root<MasterDataSource> root, CriteriaQuery<?> query, CriteriaBuilder builder, SingleCriterion criterion);

    @QueryCriteria({
        @QueryCriterion(key = "createdAt", operator = Operator.DATE_GREATER_THAN_EQUAL),
        @QueryCriterion(key = "updatedAt", operator = Operator.DATE_GREATER_THAN_EQUAL),
        @QueryCriterion(key = "lastSyncAt", operator = Operator.DATE_GREATER_THAN_EQUAL),
        @QueryCriterion(key = "cacheDurationMinutes", operator = Operator.GREATER_THAN_EQUAL)
    })
    @Override
    Predicate searchGreaterThanOrEqualTo(Root<MasterDataSource> root, CriteriaQuery<?> query, CriteriaBuilder builder,
                                         SingleCriterion criterion);

    @QueryCriteria({
        @QueryCriterion(key = "createdAt", operator = Operator.DATE_LESS_THAN_EQUAL),
        @QueryCriterion(key = "updatedAt", operator = Operator.DATE_LESS_THAN_EQUAL),
        @QueryCriterion(key = "lastSyncAt", operator = Operator.DATE_LESS_THAN_EQUAL),
        @QueryCriterion(key = "cacheDurationMinutes", operator = Operator.LESS_THAN_EQUAL)
    })
    @Override
    Predicate searchLessThanOrEqualTo(Root<MasterDataSource> root, CriteriaQuery<?> query, CriteriaBuilder builder,
                                      SingleCriterion criterion);
}
