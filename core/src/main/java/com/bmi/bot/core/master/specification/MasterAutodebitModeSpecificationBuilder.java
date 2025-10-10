package com.bmi.bot.core.master.specification;

import com.bmi.bot.core.master.entity.MasterAutodebitMode;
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
public interface MasterAutodebitModeSpecificationBuilder extends EntitySpecificationBuilder<MasterAutodebitMode> {

    @QueryCriteria({
        @QueryCriterion(key = "code", operator = Operator.LIKE),
        @QueryCriterion(key = "name", operator = Operator.LIKE),
        @QueryCriterion(key = "isActive", operator = Operator.EQUAL)
    })
    @Override
    Predicate searchEqual(Root<MasterAutodebitMode> root, CriteriaQuery<?> query, CriteriaBuilder builder, SingleCriterion criterion);
}


