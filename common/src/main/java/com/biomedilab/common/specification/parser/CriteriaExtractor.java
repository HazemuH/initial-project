package com.biomedilab.common.specification.parser;

import com.biomedilab.common.specification.criteria.ComposedCriterion;
import com.biomedilab.common.specification.criteria.Criteria;
import com.biomedilab.common.specification.criteria.Criterion;
import com.biomedilab.common.specification.criteria.SingleCriterion;
import com.biomedilab.common.specification.operation.LogicalOperand;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public abstract class CriteriaExtractor {

    /**
     * A helper method to find and extract specific criterion from {@link Criteria}
     * by {@link CriteriaFilter#key}, {@link CriteriaFilter#operation} or {@link CriteriaFilter#value}
     * All above are optional, you can search only by one filter above.
     * If you extract it from criteria, criteria you passed on will be immutable and not extracted.
     * The extracted criteria will be returned in {@link Result} with the criterion you extracted from
     *
     * @param criteria must not be null
     * @param filter may be null and will replaced with default filter
     * @return {@link Result}
     */
    public static Result extract(Criteria criteria, CriteriaFilter filter) {
        CriterionResult result = extract(criteria.getCriterion(), filter);
        if (result.getCriterion() == null) {
           return new Result(result.getExtractedValues(), Criteria.where(Criterion.EMPTY));
        } else {
            return new Result(result.getExtractedValues(), Criteria.where(result.getCriterion()));
        }
    }

    private static CriterionResult extract(Criterion criterion, CriteriaFilter filter) {
        if (criterion instanceof Criteria) {
            return extract(((Criteria) criterion).getCriterion(), filter);
        } else if (criterion instanceof ComposedCriterion) {
            ComposedCriterion composedCriterion = (ComposedCriterion) criterion;
            CriterionResult lhs = extract(composedCriterion.getLhs(), filter);
            CriterionResult rhs = extract(composedCriterion.getRhs(), filter);
            List<SingleCriterion> values = new ArrayList<>();
            values.addAll(lhs.getExtractedValues());
            values.addAll(rhs.getExtractedValues());
            if (lhs.getCriterion() == null && rhs.getCriterion() == null) {
                return new CriterionResult(values, null);
            } else if (lhs.getCriterion() == null) {
                return new CriterionResult(values, rhs.getCriterion());
            } else if (rhs.getCriterion() == null) {
                return new CriterionResult(values, lhs.getCriterion());
            } else {
                return new CriterionResult(values,
                    LogicalOperand.AND.equals(composedCriterion.getLogicalOperand())
                        ? Criteria.where(lhs.getCriterion()).and(rhs.getCriterion())
                        : Criteria.where(lhs.getCriterion()).or(rhs.getCriterion()));
            }
        }  else if (criterion instanceof SingleCriterion)  {
            SingleCriterion singleCriterion = (SingleCriterion) criterion;
            if (filter.isMatch(singleCriterion)) {
                return new CriterionResult(Collections.singletonList(singleCriterion), null);
            } else {
                return new CriterionResult(Collections.emptyList(), criterion);
            }
        } else {
            return new CriterionResult(Collections.emptyList(), null);
        }
    }

    @Getter
    @AllArgsConstructor
    public static class Result {
        private final List<SingleCriterion> extractedValues;
        private final Criteria criteria;
    }

    @Getter
    @AllArgsConstructor
    public static class CriterionResult {
        private final List<SingleCriterion> extractedValues;
        private final Criterion criterion;
    }

}
