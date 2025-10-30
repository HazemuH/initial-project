package com.biomedilab.common.specification.executor;

import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;

public interface OperationExecutor {

    Predicate execute(Root<?> root, CriteriaQuery<?> query, CriteriaBuilder builder, Object value);
}
