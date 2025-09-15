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
        @QueryCriterion(key = "productCategory.id", operator = Operator.EQUAL),
        @QueryCriterion(key = "status", operator = Operator.EQUAL)
    })
    @Override
    Predicate searchEqual(Root<WhistleReport> root, CriteriaQuery<?> query, CriteriaBuilder builder, SingleCriterion criterion);
}
