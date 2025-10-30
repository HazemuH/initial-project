package com.biomedilab.common.specification.parser;

import com.biomedilab.common.specification.criteria.ComposedCriterion;
import com.biomedilab.common.specification.criteria.Criteria;
import com.biomedilab.common.specification.criteria.Criterion;
import com.biomedilab.common.specification.criteria.SingleCriterion;
import com.biomedilab.common.specification.operation.SearchOperation;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public abstract class CriteriaFinder {

    /**
     * A helper method to find specific criterion from <code>String</code>
     * by {@link CriteriaFilter#key}, {@link CriteriaFilter#operation} or {@link CriteriaFilter#value}
     * All above are optional, you can search only by one filter above.
     *
     * @param query must not be null
     * @param filter may be null and will replaced with default filter
     * @return list of <code>SingleCriterion</code>
     */
    public static List<SingleCriterion> find(String query, CriteriaFilter filter) {
        CriteriaFilter defaultFilter = Optional.ofNullable(filter).orElseGet(() -> CriteriaFilter.builder().build());
        Pattern pattern = defaultFilter.getPattern();
        Matcher matcher = pattern.matcher(query);
        List<SingleCriterion> criteria = new ArrayList<>();
        while (matcher.find()) {
            criteria.add(SingleCriterion.build(
                matcher.group(CriteriaFilter.KEY_INDEX),
                SearchOperation.getOperation(matcher.group(CriteriaFilter.OPERATION_INDEX)),
                matcher.group(CriteriaFilter.VALUE_INDEX)
            ));
        }
        return criteria;
    }

    public static List<SingleCriterion> find(String query) {
        return find(query, null);
    }

    /**
     * A helper method to find specific criterion from <code>Criterion</code>
     * by {@link CriteriaFilter#key}, {@link CriteriaFilter#operation} or {@link CriteriaFilter#value}
     * All above are optional, you can search only by one filter above.
     *
     * @param criterion must not be null
     * @param filter may be null and will replaced with default filter
     * @return list of <code>SingleCriterion</code>
     */
    public static List<SingleCriterion> find(Criterion criterion, CriteriaFilter filter) {
        if (criterion instanceof Criteria) {
            return find(((Criteria) criterion).getCriterion(), filter);
        } else if (criterion instanceof ComposedCriterion) {
            ComposedCriterion composedCriterion = (ComposedCriterion) criterion;
            List<SingleCriterion> lhs = find(composedCriterion.getLhs(), filter);
            List<SingleCriterion> rhs = find(composedCriterion.getRhs(), filter);
            List<SingleCriterion> values = new ArrayList<>();
            values.addAll(lhs);
            values.addAll(rhs);
            return values;
        }  else if (criterion instanceof SingleCriterion) {
            SingleCriterion singleCriterion = (SingleCriterion) criterion;
            if (filter.isMatch(singleCriterion)) {
                return Collections.singletonList(singleCriterion);
            } else {
                return Collections.emptyList();
            }
        } else {
            return Collections.emptyList();
        }
    }

}
