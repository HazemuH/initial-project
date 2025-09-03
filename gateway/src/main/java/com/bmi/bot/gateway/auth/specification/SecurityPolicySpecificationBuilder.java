package com.bmi.bot.gateway.auth.specification;

import com.bmi.bot.gateway.auth.entity.SecurityPolicy;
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
public interface SecurityPolicySpecificationBuilder extends EntitySpecificationBuilder<SecurityPolicy> {

	@QueryCriteria({
		@QueryCriterion(key = "policyName", operator = Operator.LIKE),
		@QueryCriterion(key = "policyDescription", operator = Operator.LIKE),
		@QueryCriterion(key = "active"),
		@QueryCriterion(key = "defaultPolicy")
	})
	@Override
	Predicate searchEqual(Root<SecurityPolicy> root, CriteriaQuery<?> query, CriteriaBuilder builder, SingleCriterion criterion);

	@QueryCriteria({
		@QueryCriterion(key = "createdAt", operator = Operator.DATE_GREATER_THAN_EQUAL),
		@QueryCriterion(key = "updatedAt", operator = Operator.DATE_GREATER_THAN_EQUAL)
	})
	@Override
	Predicate searchGreaterThanOrEqualTo(Root<SecurityPolicy> root, CriteriaQuery<?> query, CriteriaBuilder builder, SingleCriterion criterion);

	@QueryCriteria({
		@QueryCriterion(key = "createdAt", operator = Operator.DATE_LESS_THAN_EQUAL),
		@QueryCriterion(key = "updatedAt", operator = Operator.DATE_LESS_THAN_EQUAL)
	})
	@Override
	Predicate searchLessThanOrEqualTo(Root<SecurityPolicy> root, CriteriaQuery<?> query, CriteriaBuilder builder, SingleCriterion criterion);
}


