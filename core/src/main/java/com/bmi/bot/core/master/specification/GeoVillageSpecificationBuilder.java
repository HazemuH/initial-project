package com.bmi.bot.core.master.specification;

import com.bmi.bot.core.master.entity.GeoVillage;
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
public interface GeoVillageSpecificationBuilder extends EntitySpecificationBuilder<GeoVillage> {

    @QueryCriteria({
        @QueryCriterion(key = "code", operator = Operator.LIKE),
        @QueryCriterion(key = "name", operator = Operator.LIKE),
        @QueryCriterion(key = "districtCode", operator = Operator.EQUAL),
        @QueryCriterion(key = "isActive", operator = Operator.EQUAL)
    })
    @Override
    Predicate searchEqual(Root<GeoVillage> root, CriteriaQuery<?> query, CriteriaBuilder builder, SingleCriterion criterion);
}


