package com.biomedilab.common.specification.parser;

import com.biomedilab.common.specification.criteria.SingleCriterion;
import com.biomedilab.common.specification.operation.SearchOperation;
import lombok.Builder;

import java.util.regex.Pattern;

@Builder
public class CriteriaFilter {

    static final int KEY_INDEX = 1;
    static final int OPERATION_INDEX = 2;
    static final int VALUE_INDEX = 3;

    String key;

    SearchOperation operation;

    String value;

    public boolean isMatch(SingleCriterion criterion) {
        return (this.key == null || criterion.getKey().equals(this.key))
            && (this.operation == null || criterion.getOperation().equals(this.operation))
            && (this.value == null || criterion.getValue().equals(this.value));
    }

    Pattern getPattern() {
        StringBuilder builder = new StringBuilder();
        builder.append('(');
        builder.append(key == null ? "\\w+?" : "\\b".concat(key).concat("\\b"));
        builder.append(')');
        builder.append('(');
        builder.append(operation == null ? ":|<|>" : operation.getValue());
        builder.append(')');
        builder.append('(');
        builder.append(value == null ? "[^,|><()]*" : "\\b".concat(value).concat("\\b"));
        builder.append(')');
        return Pattern.compile(builder.toString());
    }
}
