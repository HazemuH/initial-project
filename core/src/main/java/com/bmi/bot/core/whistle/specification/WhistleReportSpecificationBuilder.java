package com.bmi.bot.core.whistle.specification;

import com.bmi.bot.core.whistle.entity.WhistleReport;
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
public interface WhistleReportSpecificationBuilder extends EntitySpecificationBuilder<WhistleReport> {

    @QueryCriteria({
        @QueryCriterion(key = "ticketNo", operator = Operator.LIKE),
        @QueryCriterion(key = "status", operator = Operator.EQUAL),
        @QueryCriterion(key = "reporterName", operator = Operator.LIKE),
        @QueryCriterion(key = "reporterEmail", operator = Operator.LIKE),
        @QueryCriterion(key = "reporterPhone", operator = Operator.LIKE),
        @QueryCriterion(key = "category", operator = Operator.EQUAL),
        @QueryCriterion(key = "reportedPersonName", operator = Operator.LIKE),
        @QueryCriterion(key = "reportedPersonPosition", operator = Operator.LIKE),
        @QueryCriterion(key = "timeOfIncident", operator = Operator.LIKE),
        @QueryCriterion(key = "location", operator = Operator.LIKE),
        @QueryCriterion(key = "nominal", operator = Operator.LIKE),
        @QueryCriterion(key = "createdAt", operator = Operator.LOCAL_DATE_TIME_GREATER_THAN_EQUAL),
        @QueryCriterion(key = "createdAt", operator = Operator.LOCAL_DATE_TIME_LESS_THAN_EQUAL),
        @QueryCriterion(key = "updatedAt", operator = Operator.LOCAL_DATE_TIME_GREATER_THAN_EQUAL),
        @QueryCriterion(key = "updatedAt", operator = Operator.LOCAL_DATE_TIME_LESS_THAN_EQUAL),
        @QueryCriterion(key = "createdBy", operator = Operator.LIKE),
        @QueryCriterion(key = "updatedBy", operator = Operator.LIKE)
    })
    @Override
    Predicate searchEqual(Root<WhistleReport> root, CriteriaQuery<?> query, CriteriaBuilder builder, SingleCriterion criterion);

    @QueryCriteria({
        @QueryCriterion(key = "createdAt", operator = Operator.LOCAL_DATE_TIME_GREATER_THAN_EQUAL),
        @QueryCriterion(key = "updatedAt", operator = Operator.LOCAL_DATE_TIME_GREATER_THAN_EQUAL)
    })
    @Override
    Predicate searchGreaterThanOrEqualTo(Root<WhistleReport> root, CriteriaQuery<?> query, CriteriaBuilder builder, SingleCriterion criterion);

    @QueryCriteria({
        @QueryCriterion(key = "createdAt", operator = Operator.LOCAL_DATE_TIME_LESS_THAN_EQUAL),
        @QueryCriterion(key = "updatedAt", operator = Operator.LOCAL_DATE_TIME_LESS_THAN_EQUAL)
    })
    @Override
    Predicate searchLessThanOrEqualTo(Root<WhistleReport> root, CriteriaQuery<?> query, CriteriaBuilder builder, SingleCriterion criterion);
}
