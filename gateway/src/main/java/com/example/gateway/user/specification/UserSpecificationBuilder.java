package com.example.gateway.user.specification;

import com.example.gateway.auth.entity.User;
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

