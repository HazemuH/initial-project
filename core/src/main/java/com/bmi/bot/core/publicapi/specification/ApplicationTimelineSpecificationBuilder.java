package com.bmi.bot.core.publicapi.specification;

import com.bmi.bot.core.publicapi.entity.ApplicationTimeline;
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
public interface ApplicationTimelineSpecificationBuilder extends EntitySpecificationBuilder<ApplicationTimeline> {

    @QueryCriteria({
        @QueryCriterion(key = "applicationId", value = "application.id", operator = Operator.EQUAL),
        @QueryCriterion(key = "stepKeyPrefix", value = "stepKey", operator = Operator.LIKE)
    })
    @Override
    Predicate searchEqual(Root<ApplicationTimeline> root, CriteriaQuery<?> query, CriteriaBuilder builder, SingleCriterion criterion);
}


