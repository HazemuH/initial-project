package com.example.gateway.rbac.specification;

import com.example.gateway.auth.entity.UserRole;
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
public interface UserRoleSpecificationBuilder extends EntitySpecificationBuilder<UserRole> {

    @QueryCriteria({
        @QueryCriterion(key = "userId", value = "user.id"),
        @QueryCriterion(key = "username", value = "user.username", operator = Operator.LIKE),
        @QueryCriterion(key = "roleId", value = "role.id"),
        @QueryCriterion(key = "roleName", value = "role.roleName", operator = Operator.LIKE),
        @QueryCriterion(key = "active"),
        @QueryCriterion(key = "assignedAt", operator = Operator.DATE_GREATER_THAN_EQUAL)
    })
    @Override
    Predicate searchEqual(Root<UserRole> root, CriteriaQuery<?> query, CriteriaBuilder builder, SingleCriterion criterion);

    @QueryCriteria({
        @QueryCriterion(key = "assignedAt", operator = Operator.DATE_LESS_THAN_EQUAL),
        @QueryCriterion(key = "expiresAt", operator = Operator.DATE_LESS_THAN_EQUAL)
    })
    @Override
    Predicate searchLessThanOrEqualTo(Root<UserRole> root, CriteriaQuery<?> query, CriteriaBuilder builder, SingleCriterion criterion);
}

