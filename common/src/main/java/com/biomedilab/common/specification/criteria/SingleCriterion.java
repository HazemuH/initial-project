package com.biomedilab.common.specification.criteria;

import com.biomedilab.common.specification.builder.EntitySpecificationBuilder;
import com.biomedilab.common.specification.operation.SearchOperation;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.util.StringUtils;

import java.util.List;

/**
 * A {@link Criterion} to store <code>key</code>, <code>operation</code>, <code>value</code> from query.
 * Supported key is Alphabetic
 * <p>
 * Supported {@link SearchOperation} are {@link SearchOperation#EQUAL}, {@link SearchOperation#LESS_THAN_OR_EQUAL},
 * and {@link SearchOperation#GREATER_THAN_OR_EQUAL}.
 * <p>
 * Supported value is any character except reserved character which are <code>|</code>, <code>,</code>, <code>(</code>
 * , <code>)</code>, <code>:</code>, <code><lt/></code>, and <code><gt/></code>
 */
public final class SingleCriterion implements Criterion {

    private String key;
    private SearchOperation operation;
    private Object value;

    private SingleCriterion(String key, SearchOperation operation, Object value) {
        this.key = key;
        this.operation = operation;
        this.value = value;
    }

    public static SingleCriterion build(String key, SearchOperation operation, Object value) {
        return new SingleCriterion(key, operation, value);
    }

    public static SingleCriterion eq(String key, Object value) {
        return build(key, SearchOperation.EQUAL, value);
    }

    public static SingleCriterion eq(String key, List<String> values) {
        return build(key, SearchOperation.EQUAL, StringUtils.collectionToDelimitedString(values, ";"));
    }

    public static SingleCriterion gte(String key, Object value) {
        return build(key, SearchOperation.GREATER_THAN_OR_EQUAL, value);
    }

    public static SingleCriterion lte(String key, Object value) {
        return build(key, SearchOperation.LESS_THAN_OR_EQUAL, value);
    }

    @Override
    public <T> Specification<T> toSpecification(EntitySpecificationBuilder<T> specificationBuilder) {
        SingleCriterion singleCriterion = this;
        if (singleCriterion.getValue() != null && StringUtils.hasText(singleCriterion.getValue()
            .toString())) {
            return specificationBuilder.build(singleCriterion);
        } else {
            return null;
        }
    }

    @Override
    public String toString() {
        return key.concat(String.valueOf(operation.getValue()))
            .concat(value.toString());
    }

    @Override
    public boolean equals(Object o) {
        return (o instanceof SingleCriterion) && toString().equals(o.toString());
    }

    @Override
    public int hashCode() {
        return toString().hashCode();
    }

    public String getKey() {
        return key;
    }

    public void setKey(String key) {
        this.key = key;
    }

    public SearchOperation getOperation() {
        return operation;
    }

    public void setOperation(SearchOperation operation) {
        this.operation = operation;
    }

    public Object getValue() {
        return value;
    }

    public void setValue(Object value) {
        this.value = value;
    }
}
