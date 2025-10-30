package com.biomedilab.gateway.user.specification;

import com.biomedilab.gateway.auth.entity.User;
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
public interface UserSpecificationBuilder extends EntitySpecificationBuilder<User> {

	@QueryCriteria({
		@QueryCriterion(key = "username", operator = Operator.LIKE),
		@QueryCriterion(key = "email", operator = Operator.LIKE),
		@QueryCriterion(key = "fullName", operator = Operator.LIKE),
		@QueryCriterion(key = "department", operator = Operator.LIKE),
		@QueryCriterion(key = "employeeId", operator = Operator.LIKE),
		@QueryCriterion(key = "isActive"),
		@QueryCriterion(key = "isLocked")
	})
	@Override
	Predicate searchEqual(Root<User> root, CriteriaQuery<?> query, CriteriaBuilder builder, SingleCriterion criterion);

	@QueryCriteria({
		@QueryCriterion(key = "createdAt", operator = Operator.DATE_GREATER_THAN_EQUAL),
		@QueryCriterion(key = "updatedAt", operator = Operator.DATE_GREATER_THAN_EQUAL)
	})
	@Override
	Predicate searchGreaterThanOrEqualTo(Root<User> root, CriteriaQuery<?> query, CriteriaBuilder builder,
	                                     SingleCriterion criterion);

	@QueryCriteria({
		@QueryCriterion(key = "createdAt", operator = Operator.DATE_LESS_THAN_EQUAL),
		@QueryCriterion(key = "updatedAt", operator = Operator.DATE_LESS_THAN_EQUAL)
	})
	@Override
	Predicate searchLessThanOrEqualTo(Root<User> root, CriteriaQuery<?> query, CriteriaBuilder builder,
	                                  SingleCriterion criterion);
}

