package com.bmi.bot.core.application.specification;

import com.bmi.bot.core.application.entity.Application;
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
 * Specification builder for Application entity
 * Provides criteria-based filtering capabilities
 */
@QuerySpecificationBuilder
public interface ApplicationSpecificationBuilder extends EntitySpecificationBuilder<Application> {

    @QueryCriteria({
        @QueryCriterion(key = "applicationNumber", operator = Operator.LIKE),
        @QueryCriterion(key = "applicantId", operator = Operator.EQUAL),
        @QueryCriterion(key = "status", operator = Operator.EQUAL),
        @QueryCriterion(key = "reviewLevel", operator = Operator.EQUAL),
        @QueryCriterion(key = "currentReviewerId", operator = Operator.EQUAL),
        @QueryCriterion(key = "currentReviewerRole", operator = Operator.EQUAL),
        @QueryCriterion(key = "priority", operator = Operator.EQUAL),
        @QueryCriterion(key = "createdBy", operator = Operator.LIKE),
        @QueryCriterion(key = "updatedBy", operator = Operator.LIKE)
    })
    @Override
    Predicate searchEqual(Root<Application> root, CriteriaQuery<?> query, CriteriaBuilder builder, SingleCriterion criterion);

    @QueryCriteria({
        @QueryCriterion(key = "createdAt", operator = Operator.DATE_GREATER_THAN_EQUAL),
        @QueryCriterion(key = "updatedAt", operator = Operator.DATE_GREATER_THAN_EQUAL),
        @QueryCriterion(key = "submittedAt", operator = Operator.DATE_GREATER_THAN_EQUAL),
        @QueryCriterion(key = "adminReviewStartedAt", operator = Operator.DATE_GREATER_THAN_EQUAL),
        @QueryCriterion(key = "supervisorReviewStartedAt", operator = Operator.DATE_GREATER_THAN_EQUAL),
        @QueryCriterion(key = "approvedAt", operator = Operator.DATE_GREATER_THAN_EQUAL),
        @QueryCriterion(key = "rejectedAt", operator = Operator.DATE_GREATER_THAN_EQUAL),
        @QueryCriterion(key = "slaDeadline", operator = Operator.DATE_GREATER_THAN_EQUAL)
    })
    @Override
    Predicate searchGreaterThanOrEqualTo(Root<Application> root, CriteriaQuery<?> query, CriteriaBuilder builder,
                                         SingleCriterion criterion);

    @QueryCriteria({
        @QueryCriterion(key = "createdAt", operator = Operator.DATE_LESS_THAN_EQUAL),
        @QueryCriterion(key = "updatedAt", operator = Operator.DATE_LESS_THAN_EQUAL),
        @QueryCriterion(key = "submittedAt", operator = Operator.DATE_LESS_THAN_EQUAL),
        @QueryCriterion(key = "adminReviewStartedAt", operator = Operator.DATE_LESS_THAN_EQUAL),
        @QueryCriterion(key = "supervisorReviewStartedAt", operator = Operator.DATE_LESS_THAN_EQUAL),
        @QueryCriterion(key = "approvedAt", operator = Operator.DATE_LESS_THAN_EQUAL),
        @QueryCriterion(key = "rejectedAt", operator = Operator.DATE_LESS_THAN_EQUAL),
        @QueryCriterion(key = "slaDeadline", operator = Operator.DATE_LESS_THAN_EQUAL)
    })
    @Override
    Predicate searchLessThanOrEqualTo(Root<Application> root, CriteriaQuery<?> query, CriteriaBuilder builder,
                                      SingleCriterion criterion);
}
