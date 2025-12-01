package com.example.core.master.specification;

import com.example.core.master.entity.MasterNationality;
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
public interface MasterNationalitySpecificationBuilder extends EntitySpecificationBuilder<MasterNationality> {

    @QueryCriteria({
        @QueryCriterion(key = "code", operator = Operator.LIKE),
        @QueryCriterion(key = "name", operator = Operator.LIKE),
        @QueryCriterion(key = "isActive", operator = Operator.EQUAL)
    })
    @Override
    Predicate searchEqual(Root<MasterNationality> root, CriteriaQuery<?> query, CriteriaBuilder builder, SingleCriterion criterion);
}


