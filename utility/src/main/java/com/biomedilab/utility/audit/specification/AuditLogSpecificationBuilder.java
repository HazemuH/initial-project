package com.biomedilab.utility.audit.specification;

import com.biomedilab.utility.audit.AuditLog;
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
public interface AuditLogSpecificationBuilder extends EntitySpecificationBuilder<AuditLog> {

    @QueryCriteria({
        @QueryCriterion(key = "username", operator = Operator.LIKE),
        @QueryCriterion(key = "eventType", operator = Operator.EQUAL),
        @QueryCriterion(key = "module", operator = Operator.EQUAL),
        @QueryCriterion(key = "status", operator = Operator.EQUAL),
        @QueryCriterion(key = "role", operator = Operator.EQUAL),
        @QueryCriterion(key = "clientIp", operator = Operator.LIKE),
        @QueryCriterion(key = "device", operator = Operator.LIKE),
        @QueryCriterion(key = "path", operator = Operator.LIKE),
        @QueryCriterion(key = "resource", operator = Operator.LIKE)
    })
    @Override
    Predicate searchEqual(Root<AuditLog> root, CriteriaQuery<?> query, CriteriaBuilder builder, SingleCriterion criterion);

    @QueryCriteria({
        @QueryCriterion(key = "occurredAt", operator = Operator.LOCAL_DATE_GREATER_THAN_EQUAL)
    })
    @Override
    Predicate searchGreaterThanOrEqualTo(Root<AuditLog> root, CriteriaQuery<?> query, CriteriaBuilder builder,
                                         SingleCriterion criterion);

    @QueryCriteria({
        @QueryCriterion(key = "occurredAt", operator = Operator.LOCAL_DATE_LESS_THAN_EQUAL)
    })
    @Override
    Predicate searchLessThanOrEqualTo(Root<AuditLog> root, CriteriaQuery<?> query, CriteriaBuilder builder,
                                      SingleCriterion criterion);
}


