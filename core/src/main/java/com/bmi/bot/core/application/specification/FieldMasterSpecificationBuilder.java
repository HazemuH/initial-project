package com.bmi.bot.core.application.specification;

import com.bmi.bot.core.application.entity.FieldMaster;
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
 * Specification builder for FieldMaster entity
 * Provides criteria-based filtering capabilities
 */
@QuerySpecificationBuilder
public interface FieldMasterSpecificationBuilder extends EntitySpecificationBuilder<FieldMaster> {

    @QueryCriteria({
        @QueryCriterion(key = "fieldName", operator = Operator.LIKE),
        @QueryCriterion(key = "fieldType", operator = Operator.EQUAL),
        @QueryCriterion(key = "fieldCategory", operator = Operator.EQUAL),
        @QueryCriterion(key = "description", operator = Operator.LIKE),
        @QueryCriterion(key = "isMandatory", operator = Operator.EQUAL),
        @QueryCriterion(key = "customerVisible", operator = Operator.EQUAL),
        @QueryCriterion(key = "adminVisible", operator = Operator.EQUAL),
        @QueryCriterion(key = "customerStepNumber", operator = Operator.EQUAL),
        @QueryCriterion(key = "adminStepNumber", operator = Operator.EQUAL),
        @QueryCriterion(key = "customerSection", operator = Operator.LIKE),
        @QueryCriterion(key = "adminSection", operator = Operator.LIKE),
        @QueryCriterion(key = "adminCanRevise", operator = Operator.EQUAL),
        @QueryCriterion(key = "customerRevisionRequired", operator = Operator.EQUAL),
        @QueryCriterion(key = "isSensitiveData", operator = Operator.EQUAL),
        @QueryCriterion(key = "sensitivityLevel", operator = Operator.EQUAL),
        @QueryCriterion(key = "createdBy", operator = Operator.LIKE),
        @QueryCriterion(key = "updatedBy", operator = Operator.LIKE)
    })
    @Override
    Predicate searchEqual(Root<FieldMaster> root, CriteriaQuery<?> query, CriteriaBuilder builder, SingleCriterion criterion);

    @QueryCriteria({
        @QueryCriterion(key = "createdAt", operator = Operator.DATE_GREATER_THAN_EQUAL),
        @QueryCriterion(key = "updatedAt", operator = Operator.DATE_GREATER_THAN_EQUAL),
        @QueryCriterion(key = "customerDisplayOrder", operator = Operator.GREATER_THAN_EQUAL),
        @QueryCriterion(key = "adminDisplayOrder", operator = Operator.GREATER_THAN_EQUAL)
    })
    @Override
    Predicate searchGreaterThanOrEqualTo(Root<FieldMaster> root, CriteriaQuery<?> query, CriteriaBuilder builder,
                                         SingleCriterion criterion);

    @QueryCriteria({
        @QueryCriterion(key = "createdAt", operator = Operator.DATE_LESS_THAN_EQUAL),
        @QueryCriterion(key = "updatedAt", operator = Operator.DATE_LESS_THAN_EQUAL),
        @QueryCriterion(key = "customerDisplayOrder", operator = Operator.LESS_THAN_EQUAL),
        @QueryCriterion(key = "adminDisplayOrder", operator = Operator.LESS_THAN_EQUAL)
    })
    @Override
    Predicate searchLessThanOrEqualTo(Root<FieldMaster> root, CriteriaQuery<?> query, CriteriaBuilder builder,
                                      SingleCriterion criterion);
}
