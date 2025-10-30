package com.biomedilab.common.specification.criteria;

import com.biomedilab.common.specification.builder.EntitySpecificationBuilder;
import com.biomedilab.common.specification.operation.LogicalOperand;
import com.biomedilab.common.specification.parser.CriteriaParser;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.util.Assert;

/**
 * A {@link Criterion} to wrap another {@link Criterion} implementation
 */
public class Criteria implements Criterion {

    private final Criterion criterion;

    public Criteria(Criterion criterion) {
        this.criterion = criterion != null ? criterion : Criterion.EMPTY;
    }
    /**
     * Creates a new {@link Criteria} wrapper for the given {@link Criterion}.
     *
     * @param criterion must not be {@literal null}
     */
    public static Criteria where(Criterion criterion) {
        return new Criteria(criterion);
    }
    /**
     * Parse to new {@link Criteria} for the given {@link String}.
     * To see valid format and invalid format you can see in {@link CriteriaParser#parse(String)}
     *
     * @param query may be {@literal null}
     */
    public static Criteria parse(String query) {
        return CriteriaParser.parse(query);
    }

    /**
     * Helper method to combine another criterion with operand {@link LogicalOperand#AND}
     *
     * @param other must not be null
     * @return {@link Criteria} cannot be null
     */
    public Criteria and(Criterion other) {
        return operand(other, LogicalOperand.AND);
    }

    /**
     * Helper method to combine another criterion with operand {@link LogicalOperand#OR}
     *
     * @param other must not be null
     * @return {@link Criteria} cannot be null
     */
    public Criteria or(Criterion other) {
        return operand(other, LogicalOperand.OR);
    }

    private Criteria operand(Criterion other, LogicalOperand operand) {
        Assert.notNull(other, "Criterion cannot be null");
        if (criterion.isEmpty()) {
            return new Criteria(other);
        } else if (other.isEmpty()) {
            return new Criteria(criterion);
        } else {
            return new Criteria(new ComposedCriterion(criterion, other, operand));
        }
    }

    @Override
    public boolean isEmpty() {
        return criterion == null || criterion.isEmpty();
    }

    public Criterion getCriterion() {
        return criterion;
    }

    @Override
    public String toString() {
        return criterion != null ? criterion.toString() : "";
    }

    @Override
    public boolean equals(Object o) {
        return (o instanceof Criteria) && toString().equals(o.toString());
    }

    @Override
    public int hashCode() {
        return toString().hashCode();
    }

    @Override
    public <T> Specification<T> toSpecification(EntitySpecificationBuilder<T> specificationBuilder) {
        if (criterion == null) {
            return null;
        }
        return criterion.toSpecification(specificationBuilder);
    }
}
