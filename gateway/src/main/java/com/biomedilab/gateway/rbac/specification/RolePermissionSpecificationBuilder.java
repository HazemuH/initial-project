package com.biomedilab.gateway.rbac.specification;

import com.biomedilab.gateway.auth.entity.RolePermission;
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
public interface RolePermissionSpecificationBuilder extends EntitySpecificationBuilder<RolePermission> {

    @QueryCriteria({
        @QueryCriterion(key = "roleId", value = "role.id"),
        @QueryCriterion(key = "roleName", value = "role.roleName", operator = Operator.LIKE),
        @QueryCriterion(key = "permissionId", value = "permission.id"),
        @QueryCriterion(key = "permissionName", value = "permission.permissionName", operator = Operator.LIKE),
        @QueryCriterion(key = "active"),
        @QueryCriterion(key = "grantedAt", operator = Operator.DATE_GREATER_THAN_EQUAL)
    })
    @Override
    Predicate searchEqual(Root<RolePermission> root, CriteriaQuery<?> query, CriteriaBuilder builder, SingleCriterion criterion);

    @QueryCriteria({
        @QueryCriterion(key = "grantedAt", operator = Operator.DATE_LESS_THAN_EQUAL)
    })
    @Override
    Predicate searchLessThanOrEqualTo(Root<RolePermission> root, CriteriaQuery<?> query, CriteriaBuilder builder, SingleCriterion criterion);
}

