package com.bmi.bot.gateway.rbac.specification;

import com.bmi.bot.gateway.auth.entity.Permission;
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


