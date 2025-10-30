package com.biomedilab.common.specification.builder;

import java.lang.IllegalArgumentException;
import com.biomedilab.common.specification.criteria.SingleCriterion;
import org.springframework.data.jpa.domain.Specification;

import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;

public interface EntitySpecificationBuilder<T> {

    String INVALID_SEARCH_CRITERIA_LOG = "Invalid Search Criterion";

    default Specification<T> build(final SingleCriterion criterion) {
        return (root, query, builder) -> {
            switch (criterion.getOperation()) {
            case EQUAL:
                return searchEqual(root, query, builder, criterion);
            case GREATER_THAN_OR_EQUAL:
                return searchGreaterThanOrEqualTo(root, query, builder, criterion);
            case LESS_THAN_OR_EQUAL:
                return searchLessThanOrEqualTo(root, query, builder, criterion);
            default:
                throw new IllegalArgumentException(INVALID_SEARCH_CRITERIA_LOG);
            }
        };
    }

    default Predicate searchEqual(Root<T> root, CriteriaQuery<?> query, CriteriaBuilder builder,
        SingleCriterion criterion) {
        throw new IllegalArgumentException(INVALID_SEARCH_CRITERIA_LOG);
    }

    default Predicate searchGreaterThanOrEqualTo(Root<T> root, CriteriaQuery<?> query, CriteriaBuilder builder,
        SingleCriterion criterion) {
        throw new IllegalArgumentException(INVALID_SEARCH_CRITERIA_LOG);
    }

    default Predicate searchLessThanOrEqualTo(Root<T> root, CriteriaQuery<?> query, CriteriaBuilder builder,
        SingleCriterion criterion) {
        throw new IllegalArgumentException(INVALID_SEARCH_CRITERIA_LOG);
    }

    default String getDescription() {
        return "";
    }
}