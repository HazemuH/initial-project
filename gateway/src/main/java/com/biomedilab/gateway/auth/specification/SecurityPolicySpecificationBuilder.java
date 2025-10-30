package com.biomedilab.gateway.auth.specification;

import com.biomedilab.gateway.auth.entity.SecurityPolicy;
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

