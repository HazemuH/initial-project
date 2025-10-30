package com.biomedilab.core.master.specification;

import com.biomedilab.core.master.entity.GeoVillage;
import com.biomedilab.common.specification.annotation.QueryCriteria;
import com.biomedilab.common.specification.annotation.QueryCriterion;
import com.biomedilab.common.specification.annotation.QuerySpecificationBuilder;
import com.biomedilab.common.specification.builder.EntitySpecificationBuilder;
import com.biomedilab.common.specification.criteria.SingleCriterion;
import com.biomedilab.common.specification.operation.Operator;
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


