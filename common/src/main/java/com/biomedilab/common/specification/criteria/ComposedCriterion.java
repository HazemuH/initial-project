package com.biomedilab.common.specification.criteria;

import com.biomedilab.common.specification.builder.EntitySpecificationBuilder;
import com.biomedilab.common.specification.operation.LogicalOperand;
import org.springframework.data.jpa.domain.Specification;

/**
 * A {@link Criterion} that combines two given {@code Criterion}s via a given {@link LogicalOperand}.
 *
 * @author Thomas Darimont
 * @since 1.6
 */
public class ComposedCriterion implements Criterion {

    private final Criterion lhs;
    private final Criterion rhs;
    private final LogicalOperand logicalOperand;

    ComposedCriterion(Criterion lhs, Criterion rhs, LogicalOperand logicalOperand) {
        this.lhs = lhs;
        this.rhs = rhs;
        this.logicalOperand = logicalOperand;
    }

    public Criterion getLhs() {
        return lhs;
    }

    public Criterion getRhs() {
        return rhs;
    }

    public LogicalOperand getLogicalOperand() {
        return logicalOperand;
    }

    @Override
    public String toString() {
        return "(" + this.getLhs().toString() + logicalOperand.getValue() + this.getRhs().toString() + ")";
    }

    @Override
    public boolean equals(Object o) {
        return (o instanceof ComposedCriterion) && toString().equals(o.toString());
    }

    @Override
    public int hashCode() {
        return toString().hashCode();
    }

    @Override
    public <T> Specification<T> toSpecification(EntitySpecificationBuilder<T> specificationBuilder) {
        ComposedCriterion composedCriterion = this;
        Specification<T> lhs = composedCriterion.getLhs().toSpecification(specificationBuilder);
        Specification<T> rhs = getRhs().toSpecification(specificationBuilder);
        if (lhs != null && rhs != null) {
            if (LogicalOperand.AND.equals(composedCriterion.getLogicalOperand())) {
                return Specification.where(lhs).and(rhs);
            } else {
                return Specification.where(lhs).or(rhs);
            }
        } else if (rhs != null) {
            return rhs;
        } else return lhs;
    }
}

