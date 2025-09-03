package com.bmi.bot.gateway.rbac.specification;

import com.bmi.bot.gateway.auth.entity.Role;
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
public interface RoleSpecificationBuilder extends EntitySpecificationBuilder<Role> {

	@QueryCriteria({
		@QueryCriterion(key = "roleName", operator = Operator.LIKE),
		@QueryCriterion(key = "roleDescription", operator = Operator.LIKE),
		@QueryCriterion(key = "active"),
		@QueryCriterion(key = "systemRole"),
		@QueryCriterion(key = "createdBy", operator = Operator.LIKE),
		@QueryCriterion(key = "updatedBy", operator = Operator.LIKE)
	})
	@Override
	Predicate searchEqual(Root<Role> root, CriteriaQuery<?> query, CriteriaBuilder builder, SingleCriterion criterion);

	@QueryCriteria({
		@QueryCriterion(key = "createdAt", operator = Operator.DATE_GREATER_THAN_EQUAL),
		@QueryCriterion(key = "updatedAt", operator = Operator.DATE_GREATER_THAN_EQUAL)
	})
	@Override
	Predicate searchGreaterThanOrEqualTo(Root<Role> root, CriteriaQuery<?> query, CriteriaBuilder builder,
											 SingleCriterion criterion);

	@QueryCriteria({
		@QueryCriterion(key = "createdAt", operator = Operator.DATE_LESS_THAN_EQUAL),
		@QueryCriterion(key = "updatedAt", operator = Operator.DATE_LESS_THAN_EQUAL)
	})
	@Override
	Predicate searchLessThanOrEqualTo(Root<Role> root, CriteriaQuery<?> query, CriteriaBuilder builder,
										  SingleCriterion criterion);
}

