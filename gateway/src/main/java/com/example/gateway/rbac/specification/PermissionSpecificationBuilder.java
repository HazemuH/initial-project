package com.example.gateway.rbac.specification;

import com.example.gateway.auth.entity.Permission;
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
public interface PermissionSpecificationBuilder extends EntitySpecificationBuilder<Permission> {

	@QueryCriteria({
		@QueryCriterion(key = "permissionName", operator = Operator.LIKE),
		@QueryCriterion(key = "permissionDescription", operator = Operator.LIKE),
		@QueryCriterion(key = "resourceType"),
		@QueryCriterion(key = "httpMethod"),
		@QueryCriterion(key = "resourcePath", operator = Operator.LIKE),
		@QueryCriterion(key = "action"),
		@QueryCriterion(key = "active")
	})
	@Override
	Predicate searchEqual(Root<Permission> root, CriteriaQuery<?> query, CriteriaBuilder builder, SingleCriterion criterion);

	@QueryCriteria({
		@QueryCriterion(key = "createdAt", operator = Operator.DATE_GREATER_THAN_EQUAL),
		@QueryCriterion(key = "updatedAt", operator = Operator.DATE_GREATER_THAN_EQUAL)
	})
	@Override
	Predicate searchGreaterThanOrEqualTo(Root<Permission> root, CriteriaQuery<?> query, CriteriaBuilder builder,
											 SingleCriterion criterion);

	@QueryCriteria({
		@QueryCriterion(key = "createdAt", operator = Operator.DATE_LESS_THAN_EQUAL),
		@QueryCriterion(key = "updatedAt", operator = Operator.DATE_LESS_THAN_EQUAL)
	})
	@Override
	Predicate searchLessThanOrEqualTo(Root<Permission> root, CriteriaQuery<?> query, CriteriaBuilder builder,
										  SingleCriterion criterion);
}

