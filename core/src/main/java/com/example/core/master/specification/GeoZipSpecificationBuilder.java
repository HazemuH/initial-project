package com.example.core.master.specification;

import com.example.core.master.entity.GeoZip;
import com.example.common.specification.annotation.QueryCriteria;
import com.example.common.specification.annotation.QueryCriterion;
import com.example.common.specification.annotation.QuerySpecificationBuilder;
import com.example.common.specification.builder.EntitySpecificationBuilder;
import com.example.common.specification.criteria.SingleCriterion;
import com.example.common.specification.operation.Operator;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;

@QuerySpecificationBuilder
public interface GeoZipSpecificationBuilder extends EntitySpecificationBuilder<GeoZip> {

    @QueryCriteria({
        @QueryCriterion(key = "code", operator = Operator.LIKE),
        @QueryCriterion(key = "areaName", value = "name", operator = Operator.LIKE),
        @QueryCriterion(key = "covered", operator = Operator.EQUAL),
        @QueryCriterion(key = "isActive", operator = Operator.EQUAL),
        @QueryCriterion(key = "villageCode", operator = Operator.EQUAL)
    })
    @Override
    Predicate searchEqual(Root<GeoZip> root, CriteriaQuery<?> query, CriteriaBuilder builder, SingleCriterion criterion);
}




