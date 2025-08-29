package com.bmi.bot.gateway.auth.specification;

import com.bmi.common.specification.annotation.QueryCriteria;
import com.bmi.common.specification.annotation.QueryCriterion;
import com.bmi.common.specification.annotation.QuerySpecificationBuilder;
import com.bmi.common.specification.builder.EntitySpecificationBuilder;
import com.bmi.common.specification.criteria.SingleCriterion;
import com.bmi.bot.gateway.auth.entity.User;

import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;

@QuerySpecificationBuilder
public interface UserSpecification extends EntitySpecificationBuilder<User> {

    @QueryCriteria({
        @QueryCriterion(key = "username"),
        @QueryCriterion(key = "department"),
        @QueryCriterion(key = "isActive"),
        @QueryCriterion(key = "email"),
        @QueryCriterion(key = "employeeId")
    })
    @Override
    Predicate searchEqual(Root<User> root, CriteriaQuery<?> query, CriteriaBuilder builder,
                          SingleCriterion criterion);
} 